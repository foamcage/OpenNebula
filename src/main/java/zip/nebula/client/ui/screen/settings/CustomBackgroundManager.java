package zip.nebula.client.ui.screen.settings;

import androidx.compose.runtime.FloatState;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.PrimitiveSnapshotStateKt;
import androidx.compose.runtime.internal.StabilityInferred;
import java.io.File;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.image.AnimatedImageAsset;
import zip.nebula.client.ui.image.ImageDecodeExceptionFormatter;
import zip.nebula.client.ui.image.RemoteImageFetcher;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class CustomBackgroundManager {
   public static final CustomBackgroundManager INSTANCE = new CustomBackgroundManager();
   public static boolean enabled;
   public static Job activeJob;
   public static final AtomicLong epochCounter = new AtomicLong(0L);
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);
   public static final MutableFloatState progressState = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
   public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(true);
   public static final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(CustomBackgroundManager.Contract.Idle.INSTANCE);

   public final boolean isState() {
      androidx.compose.runtime.State state = primaryUiState;
      return (Boolean)state.getValue();
   }

   public static final void setActiveJob(Job job) {
      activeJob = job;
   }

   public static final void processCustomBackgroundManager(CustomBackgroundManager customBackgroundManager, String str, Throwable ex) {
      customBackgroundManager.processText(str, ex);
   }

   public static final void processCustomBackgroundManager(CustomBackgroundManager customBackgroundManager, CustomBackgroundManager.Contract contract) {
      customBackgroundManager.updateState(contract);
   }

   public final AnimatedImageAsset getState() {
      androidx.compose.runtime.State state = uiState;
      return (AnimatedImageAsset)state.getValue();
   }

   private void processEnabled(boolean flag) {
      MutableState state = primaryUiState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final void processTarget(AnimatedImageAsset animatedImageAsset, Exception ex) {
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> CustomBackgroundManager.processTargetPrimary(animatedImageAsset, ex)));
   }

   public final CustomBackgroundManager.Contract getStatePrimary() {
      androidx.compose.runtime.State state = secondaryUiState;
      return (CustomBackgroundManager.Contract)state.getValue();
   }

   private void updateState(CustomBackgroundManager.Contract contract) {
      MutableState state = secondaryUiState;
      state.setValue(contract);
   }

   public static final AtomicLong getEpochCounter() {
      return epochCounter;
   }

   public static void invokeWithDefaults(CustomBackgroundManager customBackgroundManager, String str, Throwable ex, int idx, Object obj) {
      if ((idx & 2) != 0) {
         ex = null;
      }

      customBackgroundManager.processText(str, ex);
   }

   public final float getFactor() {
      FloatState floatState = progressState;
      return floatState.getFloatValue();
   }

   public final void processTarget() {
      enabled = false;
      this.stopTarget();
   }

   public final void applyNumber(Number number) {
      this.processFactor(RangesKt.coerceIn(number.floatValue() / 100.0F, 0.0F, 1.0F));
   }

   public final void applyText(String str) {
      if (enabled) {
         long val = epochCounter.incrementAndGet();
         if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
         }

         if (StringsKt.isBlank(str)) {
            invokeWithDefaults(this, "Set a custom background source", null, 2, null);
         } else {
            this.updateState(CustomBackgroundManager.Contract.Loading.INSTANCE);
            activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new CustomBackgroundManager.AsyncTask(str, val, null));
         }
      }
   }

   public final void processEnabled(boolean flag, String str) {
      enabled = flag;
      if (flag) {
         this.applyText(str);
      } else {
         this.stopTarget();
      }
   }

   public final void applyEnabled(boolean flag) {
      this.processEnabled(flag);
   }

   private void processText(String str, Throwable ex) {
      this.stopTarget();
      this.updateState(new CustomBackgroundManager.Contract.Failed(str));
      NebulaChatLogger.processTextSecondary("Custom Background", str);
      if (ex != null) {
         NebulaClient.INSTANCE.getLOGGER().error("Custom background: " + str, ex);
      }
   }

   public static final boolean isEnabled() {
      return enabled;
   }

   public static final void processCustomBackgroundManagerAlt(CustomBackgroundManager customBackgroundManager, AnimatedImageAsset animatedImageAsset) {
      customBackgroundManager.updateStateAlt(animatedImageAsset);
   }

   private void updateStateAlt(AnimatedImageAsset animatedImageAsset) {
      MutableState state = uiState;
      state.setValue(animatedImageAsset);
   }

   private void stopTarget() {
      epochCounter.incrementAndGet();
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      activeJob = null;
      this.updateState(CustomBackgroundManager.Contract.Idle.INSTANCE);
      this.updateStateAlt(null);
   }

   public static final void processTargetPrimary(AnimatedImageAsset animatedImageAsset, Exception ex) {
      if (INSTANCE.getState() == animatedImageAsset) {
         INSTANCE.processText(ImageDecodeExceptionFormatter.resolveLabelForThrowable(ex, "Failed to render custom background"), ex);
      }
   }

   private void processFactor(float floatVal) {
      MutableFloatState floatState = progressState;
      floatState.setFloatValue(floatVal);
   }

   public interface Contract {
      public static final class Idle implements CustomBackgroundManager.Contract {
         public static final CustomBackgroundManager.Contract.Idle INSTANCE = new CustomBackgroundManager.Contract.Idle();

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof CustomBackgroundManager.Contract.Idle);
         }

         @Override
         public String toString() {
            return "Idle";
         }

         @Override
         public int hashCode() {
            return 280859974;
         }
      }

      public static final class Failed implements CustomBackgroundManager.Contract {
         public final String message;

         public Failed(String message2) {
            this.message = message2;
         }

         public final String getMessage() {
            return this.message;
         }

         @Override
         public String toString() {
            return "Failed(message=" + this.message + ")";
         }

         @Override
         public int hashCode() {
            return this.message.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof CustomBackgroundManager.Contract.Failed)) {
               return false;
            } else {
               CustomBackgroundManager.Contract.Failed failed = (CustomBackgroundManager.Contract.Failed)other;
               return Objects.equals(this.message, failed.message);
            }
         }
      }

      public static final class Loading implements CustomBackgroundManager.Contract {
         public static final CustomBackgroundManager.Contract.Loading INSTANCE = new CustomBackgroundManager.Contract.Loading();

         @Override
         public String toString() {
            return "Loading";
         }

         @Override
         public int hashCode() {
            return -824426870;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof CustomBackgroundManager.Contract.Loading);
         }
      }
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final String text;
      public final long timestamp;

      public AsyncTask(String text2, long timestamp2, Continuation continuation) {
         super(2, continuation);
         this.text = text2;
         this.timestamp = timestamp2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Object item;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               item = RemoteImageFetcher.INSTANCE;
               String text2 = this.text;
               File configDir = NebulaClient.INSTANCE.getConfigDir();
               Continuation continuation = this;
               this.label = 1;
               item = (RemoteImageFetcher)((RemoteImageFetcher)(item)).executeAsync(text2, configDir, continuation);
               if (item == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               item = (RemoteImageFetcher)KotlinReflectBridge.Result_unbox_impl((Result)obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         Object item2 = item;
         long timestamp2 = this.timestamp;
         if (KotlinStdlib.resultIsSuccess(item2)) {
            AnimatedImageAsset animatedImageAsset = (AnimatedImageAsset)item2;
            final long captured1 = timestamp2;
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> CustomBackgroundManager.AsyncTask.processTimestamp(captured1, animatedImageAsset)));
         }

         timestamp2 = this.timestamp;
         Throwable ex = KotlinResultUtils.exceptionOrNull(item2);
         if (ex != null) {
            Throwable ex2 = ex;
            final long captured2 = timestamp2;
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> CustomBackgroundManager.AsyncTask.processTimestampAlt(captured2, ex2)));
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new CustomBackgroundManager.AsyncTask(this.text, this.timestamp, continuation);
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((CustomBackgroundManager.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void processTimestamp(long longVal, AnimatedImageAsset animatedImageAsset) {
         if (CustomBackgroundManager.getEpochCounter().get() == longVal && CustomBackgroundManager.isEnabled()) {
            CustomBackgroundManager.processCustomBackgroundManagerAlt(CustomBackgroundManager.INSTANCE, animatedImageAsset);
            CustomBackgroundManager.setActiveJob(null);
            CustomBackgroundManager.processCustomBackgroundManager(CustomBackgroundManager.INSTANCE, CustomBackgroundManager.Contract.Idle.INSTANCE);
         }
      }

      public static final void processTimestampAlt(long longVal, Throwable ex) {
         if (CustomBackgroundManager.getEpochCounter().get() == longVal && CustomBackgroundManager.isEnabled()) {
            CustomBackgroundManager.processCustomBackgroundManager(
               CustomBackgroundManager.INSTANCE, ImageDecodeExceptionFormatter.resolveLabelForThrowable(ex, null, 1, null), ex
            );
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
