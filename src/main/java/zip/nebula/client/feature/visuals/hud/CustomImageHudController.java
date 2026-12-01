package zip.nebula.client.feature.visuals.hud;

import androidx.compose.runtime.MutableState;
import java.io.File;
import java.util.concurrent.atomic.AtomicLong;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.ui.image.AnimatedImageAsset;
import zip.nebula.client.ui.image.ImageDecodeExceptionFormatter;
import zip.nebula.client.ui.image.RemoteImageFetcher;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class CustomImageHudController {
   public final int count;
   public Job activeJob;
   public final AtomicLong atomicTimestamp;
   public String label;
   public final MutableState uiState;
   public final MutableState uiStatePrimary;
   public static final int COUNT = 8;

   public final void applyContext(AnimatedImageAsset animatedImageAsset, Exception ex) {
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> CustomImageHudController.processCustomImageHudController(this, animatedImageAsset, ex)));
   }

   public final void applyLabel(String label2) {
      long val = this.atomicTimestamp.incrementAndGet();
      if (this.activeJob != null) {
         KotlinStdlib.cancelJob(this.activeJob, null, 1);
      }

      this.label = label2;
      this.setUiStatePrimary(null);
      if (StringsKt.isBlank(label2)) {
         processCustomImageHudController(this, "Set an image source", null, 2, null);
      } else {
         this.activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new CustomImageHudController.LabelTask(label2, this, val, null));
      }
   }

   public final void updateState() {
      this.atomicTimestamp.incrementAndGet();
      if (this.activeJob != null) {
         KotlinStdlib.cancelJob(this.activeJob, null, 1);
      }

      this.activeJob = null;
      this.label = null;
      this.setUiState(null);
      this.setUiStatePrimary(null);
   }

   public final String getLabel() {
      return this.label;
   }

   public static final void processCustomImageHudController(CustomImageHudController customImageHudController, String str) {
      customImageHudController.setUiStatePrimary(str);
   }

   public static final void processCustomImageHudController(CustomImageHudController customImageHudController, AnimatedImageAsset animatedImageAsset, Exception ex) {
      if (customImageHudController.getUiState() == animatedImageAsset) {
         customImageHudController.applyLabel(ImageDecodeExceptionFormatter.resolveLabelForThrowable(ex, "Failed to render image"), ex);
      }
   }

   private void setUiStatePrimary(String str) {
      MutableState uiStatePrimary2 = this.uiStatePrimary;
      uiStatePrimary2.setValue(str);
   }

   private void applyLabel(String str, Throwable ex) {
      this.activeJob = null;
      this.setUiState(null);
      this.setUiStatePrimary(str);
      NebulaChatLogger.processTextSecondary("Custom Image HUD", "#" + this.count + ": " + str);
      if (ex != null) {
         NebulaClient.INSTANCE.getLOGGER().error("Custom image HUD #" + this.count + ": " + str, ex);
      }
   }

   public final String getUiStatePrimary() {
      androidx.compose.runtime.State uiStatePrimary2 = this.uiStatePrimary;
      return (String)uiStatePrimary2.getValue();
   }

   public static void processCustomImageHudController(CustomImageHudController customImageHudController, String str, Throwable ex, int idx, Object obj) {
      if ((idx & 2) != 0) {
         ex = null;
      }

      customImageHudController.applyLabel(str, ex);
   }

   public final int getCount() {
      return this.count;
   }

   public static final void processCustomImageHudControllerAlt(CustomImageHudController customImageHudController, AnimatedImageAsset animatedImageAsset) {
      customImageHudController.setUiState(animatedImageAsset);
   }

   private void setUiState(AnimatedImageAsset animatedImageAsset) {
      MutableState uiState2 = this.uiState;
      uiState2.setValue(animatedImageAsset);
   }

   public final AnimatedImageAsset getUiState() {
      androidx.compose.runtime.State uiState2 = this.uiState;
      return (AnimatedImageAsset)uiState2.getValue();
   }

   public static final void processCustomImageHudControllerAlt(CustomImageHudController customImageHudController, String str, Throwable ex) {
      customImageHudController.applyLabel(str, ex);
   }

   public CustomImageHudController(int count2) {
      this.count = count2;
      this.atomicTimestamp = new AtomicLong(0L);
      this.uiState = ComposeStateUtils.mutableStateOf(null);
      this.uiStatePrimary = ComposeStateUtils.mutableStateOf(null);
   }

   public static final AtomicLong computeAtomicTimestamp(CustomImageHudController customImageHudController) {
      return customImageHudController.atomicTimestamp;
   }

   public static final class LabelTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final String labelPrimary;
      public final CustomImageHudController this$0;
      public final long timestamp;

      public LabelTask(String labelPrimary2, CustomImageHudController this0, long timestamp2, Continuation continuation) {
         super(2, continuation);
         this.labelPrimary = labelPrimary2;
         this.this$0 = this0;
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
               String labelPrimary2 = this.labelPrimary;
               File baseDir = VisualsModule.INSTANCE.getConfigManager().getBaseDir();
               Continuation continuation = this;
               this.label = 1;
               item = (RemoteImageFetcher)((RemoteImageFetcher)(item)).executeAsync(labelPrimary2, baseDir, continuation);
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
         CustomImageHudController this0 = this.this$0;
         long timestamp2 = this.timestamp;
         if (KotlinStdlib.resultIsSuccess(item2)) {
            AnimatedImageAsset animatedImageAsset = (AnimatedImageAsset)item2;
            final CustomImageHudController captured1 = this0;
            final long captured2 = timestamp2;
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> CustomImageHudController.LabelTask.processCustomImageHudController(captured1, captured2, animatedImageAsset)));
         }

         this0 = this.this$0;
         timestamp2 = this.timestamp;
         Throwable ex = KotlinResultUtils.exceptionOrNull(item2);
         if (ex != null) {
            Throwable ex2 = ex;
            final CustomImageHudController captured3 = this0;
            final long captured4 = timestamp2;
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> CustomImageHudController.LabelTask.processCustomImageHudControllerAlt(captured3, captured4, ex2)));
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new CustomImageHudController.LabelTask(this.labelPrimary, this.this$0, this.timestamp, continuation);
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((CustomImageHudController.LabelTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void processCustomImageHudController(CustomImageHudController customImageHudController, long longVal, AnimatedImageAsset animatedImageAsset) {
         if (CustomImageHudController.computeAtomicTimestamp(customImageHudController).get() == longVal) {
            CustomImageHudController.processCustomImageHudControllerAlt(customImageHudController, animatedImageAsset);
            CustomImageHudController.processCustomImageHudController(customImageHudController, null);
         }
      }

      public static final void processCustomImageHudControllerAlt(CustomImageHudController customImageHudController, long longVal, Throwable ex) {
         if (CustomImageHudController.computeAtomicTimestamp(customImageHudController).get() == longVal) {
            CustomImageHudController.processCustomImageHudControllerAlt(customImageHudController, ImageDecodeExceptionFormatter.resolveLabelForThrowable(ex, null, 1, null), ex);
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
