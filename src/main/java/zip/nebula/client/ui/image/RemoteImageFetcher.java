package zip.nebula.client.ui.image;

import java.io.File;
import java.util.concurrent.CancellationException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class RemoteImageFetcher {
    public static final RemoteImageFetcher INSTANCE = new RemoteImageFetcher();

    private RemoteImageFetcher() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Object executeAsync(String url, File cacheDir, Continuation continuation) {
        AsyncTask asyncTask;
        if (continuation instanceof AsyncTask existingTask && (existingTask.coroutineLabel & Integer.MIN_VALUE) != 0) {
            existingTask.coroutineLabel -= Integer.MIN_VALUE;
            asyncTask = existingTask;
        } else {
            asyncTask = new AsyncTask(this, continuation);
        }

        Object result = asyncTask.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();

        try {
            ImageSource imageSource;
            Object stepResult;
            switch (asyncTask.coroutineLabel) {
                case 0:
                    ResultKt.throwOnFailure(result);
                    imageSource = ImageSourceValidator.INSTANCE.resolveContextForLabel(url, cacheDir);
                    asyncTask.coroutineSlot = SpillingKt.nullOutSpilledVariable(url);
                    asyncTask.coroutineSlotPrimary = SpillingKt.nullOutSpilledVariable(cacheDir);
                    asyncTask.coroutineSlotSecondary = SpillingKt.nullOutSpilledVariable(imageSource);
                    asyncTask.coroutineLabel = 1;
                    stepResult = ImageSourceValidator.INSTANCE.executeAsync(imageSource, asyncTask);
                    if (stepResult == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    imageSource = (ImageSource) asyncTask.coroutineSlotSecondary;
                    cacheDir = (File) asyncTask.coroutineSlotPrimary;
                    url = (String) asyncTask.coroutineSlot;
                    ResultKt.throwOnFailure(result);
                    stepResult = result;
                    break;
                case 2:
                    ResultKt.throwOnFailure(result);
                    return KotlinResultUtils.of(result);
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            byte[] rawBytes = (byte[]) stepResult;
            CoroutineContext decodeDispatcher = ImageDecodeDispatchers.INSTANCE.getDispatcher();
            Function2 decodeTask = new CodeArrayTask(rawBytes, null);
            asyncTask.coroutineSlot = SpillingKt.nullOutSpilledVariable(url);
            asyncTask.coroutineSlotPrimary = SpillingKt.nullOutSpilledVariable(cacheDir);
            asyncTask.coroutineSlotSecondary = SpillingKt.nullOutSpilledVariable(imageSource);
            asyncTask.coroutineSlotFallback = SpillingKt.nullOutSpilledVariable(rawBytes);
            asyncTask.coroutineLabel = 2;
            Object decodedAsset = BuildersKt.withContext(decodeDispatcher, decodeTask, asyncTask);
            if (decodedAsset == coroutineSuspended) {
                return coroutineSuspended;
            }
            return KotlinResultUtils.of(decodedAsset);
        } catch (CancellationException cancellation) {
            throw cancellation;
        } catch (Exception ex) {
            return KotlinResultUtils.of(ResultKt.createFailure(ex));
        }
    }

    public static final class CodeArrayTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final byte[] codeArray;

        @SuppressWarnings("unchecked")
        public CodeArrayTask(byte[] codeArray, Continuation<?> continuation) {
            super(2, (Continuation<Object>) continuation);
            this.codeArray = codeArray;
        }

        @Override
        public Object invokeSuspend(Object result) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(result);
            return AnimatedImageAsset.COMPANION.decode(this.codeArray);
        }

        @Override
        @SuppressWarnings("rawtypes")
        public Continuation create(Object value, Continuation continuation) {
            return new CodeArrayTask(this.codeArray, continuation);
        }

        @SuppressWarnings("rawtypes")
        public Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((CodeArrayTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return this.launchCoroutine((CoroutineScope) scope, (Continuation<?>) continuation);
        }
    }

    public static final class AsyncTask extends ContinuationImpl {
        public Object coroutineSlot;
        public Object coroutineSlotPrimary;
        public Object coroutineSlotSecondary;
        public Object coroutineSlotFallback;
        public Object result;
        public final RemoteImageFetcher this$0;
        public int coroutineLabel;

        @SuppressWarnings("unchecked")
        public AsyncTask(RemoteImageFetcher owner, Continuation<?> continuation) {
            super((Continuation<Object>) continuation);
            this.this$0 = owner;
        }

        @Override
        public Object invokeSuspend(Object result) {
            this.result = result;
            this.coroutineLabel |= Integer.MIN_VALUE;
            Object outcome = this.this$0.executeAsync(null, null, this);
            return outcome == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? outcome : KotlinStdlib.resultBox(outcome);
        }
    }
}
