package zip.nebula.client.feature.visuals.hud;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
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
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.image.AnimatedImageAsset;
import zip.nebula.client.ui.image.ImageDecodeExceptionFormatter;
import zip.nebula.client.ui.image.RemoteImageFetcher;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class CustomImageHudController {
    public static final int COUNT = 8;

    public final int count;
    public Job activeJob;
    public final AtomicLong atomicTimestamp;
    public String label;
    public final MutableState uiState;
    public final MutableState uiStatePrimary;

    public CustomImageHudController(int count) {
        this.count = count;
        this.atomicTimestamp = new AtomicLong(0L);
        this.uiState = ComposeStateUtils.mutableStateOf(null);
        this.uiStatePrimary = ComposeStateUtils.mutableStateOf(null);
    }

    public final void applyContext(AnimatedImageAsset animatedImageAsset, Exception ex) {
        NebulaRuntime.processCompletionCallbackSecondary(
            () -> CustomImageHudController.processCustomImageHudController(this, animatedImageAsset, ex)
        );
    }

    public final void applyLabel(String sourceLabel) {
        long generation = this.atomicTimestamp.incrementAndGet();
        if (this.activeJob != null) {
            KotlinStdlib.cancelJob(this.activeJob, null, 1);
        }
        this.label = sourceLabel;
        this.setUiStatePrimary(null);
        if (StringsKt.isBlank(sourceLabel)) {
            processCustomImageHudController(this, "Set an image source", null, 2, null);
        } else {
            this.activeJob = CoroutineUtils.launch(
                NebulaRuntime.getCLIENT_SCOPE(),
                new CustomImageHudController.LabelTask(sourceLabel, this, generation, null)
            );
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

    public final int getCount() {
        return this.count;
    }

    public final AnimatedImageAsset getUiState() {
        State state = this.uiState;
        return (AnimatedImageAsset) state.getValue();
    }

    public final String getUiStatePrimary() {
        State state = this.uiStatePrimary;
        return (String) state.getValue();
    }

    private void setUiState(AnimatedImageAsset animatedImageAsset) {
        this.uiState.setValue(animatedImageAsset);
    }

    private void setUiStatePrimary(String message) {
        this.uiStatePrimary.setValue(message);
    }

    private void applyLabel(String message, Throwable ex) {
        this.activeJob = null;
        this.setUiState(null);
        this.setUiStatePrimary(message);
        NebulaChatLogger.processTextSecondary("Custom Image HUD", "#" + this.count + ": " + message);
        if (ex != null) {
            NebulaClient.INSTANCE.getLOGGER().error("Custom image HUD #" + this.count + ": " + message, ex);
        }
    }

    public static final void processCustomImageHudController(CustomImageHudController controller, String message) {
        controller.setUiStatePrimary(message);
    }

    public static final void processCustomImageHudController(
        CustomImageHudController controller, AnimatedImageAsset asset, Exception ex
    ) {
        if (controller.getUiState() == asset) {
            controller.applyLabel(ImageDecodeExceptionFormatter.resolveLabelForThrowable(ex, "Failed to render image"), ex);
        }
    }

    public static void processCustomImageHudController(
        CustomImageHudController controller, String message, Throwable ex, int mask, Object marker
    ) {
        Throwable effectiveError = (mask & 2) != 0 ? null : ex;
        controller.applyLabel(message, effectiveError);
    }

    public static final void processCustomImageHudControllerAlt(
        CustomImageHudController controller, AnimatedImageAsset asset
    ) {
        controller.setUiState(asset);
    }

    public static final void processCustomImageHudControllerAlt(
        CustomImageHudController controller, String message, Throwable ex
    ) {
        controller.applyLabel(message, ex);
    }

    public static final AtomicLong computeAtomicTimestamp(CustomImageHudController controller) {
        return controller.atomicTimestamp;
    }

    public static final class LabelTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final String labelPrimary;
        public final CustomImageHudController this$0;
        public final long timestamp;

        public LabelTask(String labelPrimary, CustomImageHudController owner, long timestamp, Continuation continuation) {
            super(2, continuation);
            this.labelPrimary = labelPrimary;
            this.this$0 = owner;
            this.timestamp = timestamp;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object fetchedResult;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    File baseDir = VisualsModule.INSTANCE.getConfigManager().getBaseDir();
                    this.label = 1;
                    fetchedResult = RemoteImageFetcher.INSTANCE.executeAsync(this.labelPrimary, baseDir, this);
                    if (fetchedResult == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    fetchedResult = KotlinReflectBridge.Result_unbox_impl((Result) obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            CustomImageHudController owner = this.this$0;
            long generation = this.timestamp;
            if (KotlinStdlib.resultIsSuccess(fetchedResult)) {
                AnimatedImageAsset asset = (AnimatedImageAsset) fetchedResult;
                NebulaRuntime.processCompletionCallbackSecondary(
                    () -> CustomImageHudController.LabelTask.processCustomImageHudController(owner, generation, asset)
                );
            }

            Throwable ex = KotlinResultUtils.exceptionOrNull(fetchedResult);
            if (ex != null) {
                NebulaRuntime.processCompletionCallbackSecondary(
                    () -> CustomImageHudController.LabelTask.processCustomImageHudControllerAlt(owner, generation, ex)
                );
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new CustomImageHudController.LabelTask(this.labelPrimary, this.this$0, this.timestamp, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((CustomImageHudController.LabelTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void processCustomImageHudController(
            CustomImageHudController controller, long generation, AnimatedImageAsset asset
        ) {
            if (CustomImageHudController.computeAtomicTimestamp(controller).get() == generation) {
                CustomImageHudController.processCustomImageHudControllerAlt(controller, asset);
                CustomImageHudController.processCustomImageHudController(controller, null);
            }
        }

        public static final void processCustomImageHudControllerAlt(
            CustomImageHudController controller, long generation, Throwable ex
        ) {
            if (CustomImageHudController.computeAtomicTimestamp(controller).get() == generation) {
                String label = ImageDecodeExceptionFormatter.resolveLabelForThrowable(ex, null, 1, null);
                CustomImageHudController.processCustomImageHudControllerAlt(controller, label, ex);
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
