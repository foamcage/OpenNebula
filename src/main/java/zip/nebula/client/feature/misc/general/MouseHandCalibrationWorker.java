package zip.nebula.client.feature.misc.general;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.Base64;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.serialization.BinaryFormat;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.module.misc.MiscModule;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.rotation.human.HandTraits;
import zip.nebula.client.util.rotation.human.MeasuredHand;
import zip.nebula.client.util.rotation.human.MouseHandCalibrator;
import zip.nebula.client.util.rotation.human.MouseTrajectoryProfile;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class MouseHandCalibrationWorker {
    private static final int FULL_CALIBRATION_TURN_TARGET = 300;
    private static final int HUD_LAMBDA_KEY = -2052836646;

    public static final Function2 HUD_COMPOSABLE_CONTENT = ComposableLambdaKt.composableLambdaInstance(
        HUD_LAMBDA_KEY,
        false,
        (Function2) (composer, number) -> renderHandHud((Composer) composer, ((Number) number).intValue())
    );

    private MouseHandCalibrationWorker() {
    }

    public static Unit renderHandHud(Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            MouseHandHudOverlay.renderMouseHand(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static String encodeCalibration(MouseHandFeature.CalibrationStorage storage) {
        BinaryFormat cbor = NebulaRuntime.getCBOR();
        cbor.getSerializersModule();
        byte[] encoded = cbor.encodeToByteArray(
            MouseHandFeature.CalibrationStorage.COMPANION.getSerializer(),
            storage
        );
        return Base64.getEncoder().encodeToString(encoded);
    }

    public static MouseHandFeature.CalibrationStorage decodeCalibration(String encodedBase64) {
        BinaryFormat cbor = NebulaRuntime.getCBOR();
        byte[] bytes = Base64.getDecoder().decode(encodedBase64);
        cbor.getSerializersModule();
        return (MouseHandFeature.CalibrationStorage) cbor.decodeFromByteArray(
            MouseHandFeature.CalibrationStorage.COMPANION.getSerializer(),
            bytes
        );
    }

    public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public Object receiver;
        public final MouseTrajectoryProfile calibrationData;
        public final HandTraits handTraits;

        public AsyncFetchCoroutine(
            MouseTrajectoryProfile calibrationData,
            HandTraits handTraits,
            Continuation continuation
        ) {
            super(2, continuation);
            this.calibrationData = calibrationData;
            this.handTraits = handTraits;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            Object outcome;
            try {
                outcome = KotlinResultUtils.of(
                    MouseHandCalibrator.INSTANCE.resolveMeasuredHand(this.calibrationData, this.handTraits)
                );
            } catch (RuntimeException ex) {
                outcome = KotlinResultUtils.of(ResultKt.createFailure(ex));
            }
            final Object capturedOutcome = outcome;
            NebulaRuntime.processCompletionCallbackSecondary(
                () -> handleMeasurementCompletion(capturedOutcome, this.calibrationData)
            );
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            AsyncFetchCoroutine coroutine = new AsyncFetchCoroutine(
                this.calibrationData,
                this.handTraits,
                continuation
            );
            coroutine.receiver = obj;
            return coroutine;
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((AsyncFetchCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static void handleMeasurementCompletion(Object outcome, MouseTrajectoryProfile profile) {
            MouseHandFeature.handleMouseHandFeature(MouseHandFeature.INSTANCE, false);
            if (KotlinStdlib.resultIsSuccess(outcome)) {
                MeasuredHand measuredHand = (MeasuredHand) outcome;
                MouseHandFeature.CalibrationStorage storage = new MouseHandFeature.CalibrationStorage(profile, measuredHand);
                MouseHandFeature.getRecordedHand().setValue(encodeCalibration(storage));
                MiscModule.INSTANCE.getConfigManager().saveConfig();
                if (profile.getMovements() < FULL_CALIBRATION_TURN_TARGET) {
                    NebulaChatLogger.processText(
                        "Mouse Hand",
                        "Measured your hand from "
                            + profile.getMovements()
                            + " of the 300 turns that measure it fully. Add to the recording to measure the rest."
                    );
                } else {
                    NebulaChatLogger.processText(
                        "Mouse Hand",
                        "Measured your hand from " + profile.getMovements() + " turns."
                    );
                }
            }
            Throwable failure = KotlinResultUtils.exceptionOrNull(outcome);
            if (failure != null) {
                NebulaClient.INSTANCE.getLOGGER().error("Measuring the mouse hand failed", failure);
                NebulaChatLogger.processTextSecondary("Mouse Hand", "Couldn't measure your hand from the recording.");
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
