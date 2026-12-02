package zip.nebula.client.ui.screen.settings;

import androidx.compose.runtime.FloatState;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.PrimitiveSnapshotStateKt;
import androidx.compose.runtime.State;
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
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.image.AnimatedImageAsset;
import zip.nebula.client.ui.image.ImageDecodeExceptionFormatter;
import zip.nebula.client.ui.image.RemoteImageFetcher;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class CustomBackgroundManager {

    public static final CustomBackgroundManager INSTANCE = new CustomBackgroundManager();
    public static boolean enabled;
    public static Job activeJob;
    public static final AtomicLong epochCounter = new AtomicLong(0L);
    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);
    public static final MutableFloatState progressState = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
    public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(true);
    public static final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(Contract.Idle.INSTANCE);

    public final boolean isState() {
        State state = primaryUiState;
        return (Boolean) state.getValue();
    }

    public static final void setActiveJob(Job job) {
        activeJob = job;
    }

    public static final void processCustomBackgroundManager(
            CustomBackgroundManager customBackgroundManager,
            String str,
            Throwable ex
    ) {
        customBackgroundManager.processText(str, ex);
    }

    public static final void processCustomBackgroundManager(
            CustomBackgroundManager customBackgroundManager,
            Contract contract
    ) {
        customBackgroundManager.updateState(contract);
    }

    public final AnimatedImageAsset getState() {
        State state = uiState;
        return (AnimatedImageAsset) state.getValue();
    }

    private void processEnabled(boolean flag) {
        primaryUiState.setValue(flag);
    }

    public final void processTarget(AnimatedImageAsset animatedImageAsset, Exception ex) {
        NebulaRuntime.processCompletionCallbackSecondary(() -> processTargetPrimary(animatedImageAsset, ex));
    }

    public final Contract getStatePrimary() {
        State state = secondaryUiState;
        return (Contract) state.getValue();
    }

    private void updateState(Contract contract) {
        secondaryUiState.setValue(contract);
    }

    public static final AtomicLong getEpochCounter() {
        return epochCounter;
    }

    public static void invokeWithDefaults(
            CustomBackgroundManager customBackgroundManager,
            String str,
            Throwable ex,
            int idx,
            Object obj
    ) {
        Throwable resolvedEx = (idx & 2) != 0 ? null : ex;
        customBackgroundManager.processText(str, resolvedEx);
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
        if (!enabled) {
            return;
        }
        long epoch = epochCounter.incrementAndGet();
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }
        if (StringsKt.isBlank(str)) {
            invokeWithDefaults(this, "Set a custom background source", null, 2, null);
            return;
        }
        this.updateState(Contract.Loading.INSTANCE);
        activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new AsyncTask(str, epoch, null));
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
        this.updateState(new Contract.Failed(str));
        NebulaChatLogger.processTextSecondary("Custom Background", str);
        if (ex != null) {
            NebulaClient.INSTANCE.getLOGGER().error("Custom background: " + str, ex);
        }
    }

    public static final boolean isEnabled() {
        return enabled;
    }

    public static final void processCustomBackgroundManagerAlt(
            CustomBackgroundManager customBackgroundManager,
            AnimatedImageAsset animatedImageAsset
    ) {
        customBackgroundManager.updateStateAlt(animatedImageAsset);
    }

    private void updateStateAlt(AnimatedImageAsset animatedImageAsset) {
        uiState.setValue(animatedImageAsset);
    }

    private void stopTarget() {
        epochCounter.incrementAndGet();
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }
        activeJob = null;
        this.updateState(Contract.Idle.INSTANCE);
        this.updateStateAlt(null);
    }

    public static final void processTargetPrimary(AnimatedImageAsset animatedImageAsset, Exception ex) {
        if (INSTANCE.getState() == animatedImageAsset) {
            INSTANCE.processText(
                    ImageDecodeExceptionFormatter.resolveLabelForThrowable(ex, "Failed to render custom background"),
                    ex
            );
        }
    }

    private void processFactor(float floatVal) {
        progressState.setFloatValue(floatVal);
    }

    public interface Contract {
        final class Idle implements Contract {
            public static final Idle INSTANCE = new Idle();

            @Override
            public boolean equals(Object other) {
                return (this == other) || (other instanceof Idle);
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

        final class Failed implements Contract {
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
                }
                if (!(other instanceof Failed failed)) {
                    return false;
                }
                return Objects.equals(this.message, failed.message);
            }
        }

        final class Loading implements Contract {
            public static final Loading INSTANCE = new Loading();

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
                return (this == other) || (other instanceof Loading);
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
            Object fetched;
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    File configDir = NebulaClient.INSTANCE.getConfigDir();
                    this.label = 1;
                    fetched = RemoteImageFetcher.INSTANCE.executeAsync(this.text, configDir, this);
                    if (fetched == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> {
                    ResultKt.throwOnFailure(obj);
                    fetched = KotlinReflectBridge.Result_unbox_impl((Result) obj);
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            long requestEpoch = this.timestamp;
            if (KotlinStdlib.resultIsSuccess(fetched)) {
                AnimatedImageAsset asset = (AnimatedImageAsset) fetched;
                NebulaRuntime.processCompletionCallbackSecondary(() -> processTimestamp(requestEpoch, asset));
            }
            Throwable failure = KotlinResultUtils.exceptionOrNull(fetched);
            if (failure != null) {
                NebulaRuntime.processCompletionCallbackSecondary(() -> processTimestampAlt(requestEpoch, failure));
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(this.text, this.timestamp, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void processTimestamp(long longVal, AnimatedImageAsset animatedImageAsset) {
            if (CustomBackgroundManager.getEpochCounter().get() == longVal && CustomBackgroundManager.isEnabled()) {
                CustomBackgroundManager.processCustomBackgroundManagerAlt(INSTANCE, animatedImageAsset);
                CustomBackgroundManager.setActiveJob(null);
                CustomBackgroundManager.processCustomBackgroundManager(INSTANCE, Contract.Idle.INSTANCE);
            }
        }

        public static final void processTimestampAlt(long longVal, Throwable ex) {
            if (CustomBackgroundManager.getEpochCounter().get() == longVal && CustomBackgroundManager.isEnabled()) {
                String label = ImageDecodeExceptionFormatter.resolveLabelForThrowable(ex, null, 1, null);
                CustomBackgroundManager.processCustomBackgroundManager(INSTANCE, label, ex);
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
