package zip.nebula.client.assets;

import io.ktor.client.HttpClient;
import io.ktor.client.plugins.HttpTimeoutConfig;
import io.ktor.client.plugins.HttpTimeoutKt;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.UtilsKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpResponseKt;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import io.ktor.http.HttpStatusCode;
import io.ktor.http.HttpStatusCodeKt;
import io.ktor.utils.io.ByteReadChannel;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlinx.coroutines.JobKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.json.Json;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.dto.feature.AssetGrant;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

final class AssetRemoteLoader {
    private static final String GRANT_URL = "https://api.nebulaclient.net/assets/grant";
    private static final String DOWNLOAD_URL = "https://api.nebulaclient.net/assets/download";
    private static final int STREAM_BUFFER_SIZE = 65536;

    private AssetRemoteLoader() {
    }

    static void validateHttpResponse(HttpResponse response) {
        HttpStatusCode status = response.getStatus();
        int code = status.getValue();
        boolean transientError = (code >= 500 && code < 600)
            || Objects.equals(status, HttpStatusCode.Companion.getRequestTimeout())
            || Objects.equals(status, HttpStatusCode.Companion.getTooManyRequests());
        if (transientError) {
            throw KotlinResultUtils.sneakyThrow(new IOException("Asset request failed: HTTP " + code));
        }
        if (!HttpStatusCodeKt.isSuccess(status)) {
            throw new IllegalStateException("Asset request rejected: HTTP " + code);
        }
    }

    static Unit configureDownloadTimeout(HttpTimeoutConfig config) {
        config.setRequestTimeoutMillis(Long.MAX_VALUE);
        config.setSocketTimeoutMillis(30000L);
        return Unit.INSTANCE;
    }

    static Object fetchAssetGrant(String assetIdHash, Continuation continuation) {
        GrantRequestContinuation cont;
        if (continuation instanceof GrantRequestContinuation existing
            && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            cont = existing;
        } else {
            cont = new GrantRequestContinuation(continuation);
        }

        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object bodyObj = advanceGrantBodyFetch(assetIdHash, cont);
        if (bodyObj == coroutineSuspended) {
            return coroutineSuspended;
        }
        Json json = (Json) cont.altState;
        DeserializationStrategy strategy = (DeserializationStrategy) cont.fallbackState;
        AssetGrant grant = (AssetGrant) json.decodeFromString(strategy, (String) bodyObj);
        if (grant.getVersion() != 1 || !AssetRepository.MATCH_PATTERN.matches(grant.getCacheId())) {
            throw new IllegalStateException("Invalid asset grant");
        }
        return grant;
    }

    private static Object advanceGrantBodyFetch(String assetIdHash, GrantRequestContinuation cont) {
        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        switch (cont.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                HttpStatement statement = buildGrantStatement(assetIdHash);
                cont.state = SpillingKt.nullOutSpilledVariable(assetIdHash);
                cont.count = 1;
                Object respObj = statement.execute(cont);
                if (respObj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                return readValidatedGrantBody((HttpResponse) respObj, assetIdHash, cont);
            case 1:
                String savedHash = (String) cont.state;
                ResultKt.throwOnFailure(result);
                return readValidatedGrantBody((HttpResponse) result, savedHash, cont);
            case 2:
                ResultKt.throwOnFailure(result);
                return result;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
    }

    private static HttpStatement buildGrantStatement(String assetIdHash) {
        HttpClient client = NebulaRuntime.getHTTP_CLIENT();
        HttpRequestBuilder req = new HttpRequestBuilder();
        HttpRequestKt.url(req, GRANT_URL);
        UtilsKt.parameter(req, "id", assetIdHash);
        UtilsKt.header(req, "Authorization", "Bearer " + NebulaClient.INSTANCE.getSessionStatus());
        UtilsKt.header(req, "Cache-Control", "no-store");
        req.setMethod(HttpMethod.Get);
        return new HttpStatement(req, client);
    }

    private static Object readValidatedGrantBody(
        HttpResponse response,
        String assetIdHash,
        GrantRequestContinuation cont
    ) {
        validateHttpResponse(response);
        Json json = NebulaRuntime.getJSON();
        DeserializationStrategy strategy = AssetGrant.Companion.serializer();
        cont.state = SpillingKt.nullOutSpilledVariable(assetIdHash);
        cont.secondaryState = SpillingKt.nullOutSpilledVariable(response);
        cont.altState = json;
        cont.fallbackState = strategy;
        cont.count = 2;
        return KotlinReflectBridge.HttpResponseKt_bodyAsText$default(response, null, cont, 1, null);
    }

    static Object downloadAndDecryptAsset(String id, String rev, Path tempPath, byte[] key, byte[] ctx, Continuation continuation) {
        DownloadRequestContinuation cont;
        if (continuation instanceof DownloadRequestContinuation existing && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            cont = existing;
        } else {
            cont = new DownloadRequestContinuation(continuation);
        }

        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        try {
            switch (cont.count) {
                case 0:
                    ResultKt.throwOnFailure(cont.result);
                    ObjectRef holder = new ObjectRef();
                    saveDownloadContState(cont, id, rev, tempPath, key, ctx, holder);
                    Object execOut = buildDownloadStatement(id, rev)
                        .execute(new DownloadStreamTask(key, ctx, tempPath, holder, null), cont);
                    return execOut == coroutineSuspended ? coroutineSuspended : holder.element;
                case 1:
                    ObjectRef resumedHolder = (ObjectRef) cont.auxState;
                    ResultKt.throwOnFailure(cont.result);
                    return resumedHolder.element;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        } catch (Throwable ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    private static void saveDownloadContState(
        DownloadRequestContinuation cont,
        String id,
        String rev,
        Path tempPath,
        byte[] key,
        byte[] ctx,
        ObjectRef holder
    ) {
        cont.state = SpillingKt.nullOutSpilledVariable(id);
        cont.secondaryState = SpillingKt.nullOutSpilledVariable(rev);
        cont.altState = SpillingKt.nullOutSpilledVariable(tempPath);
        cont.fallbackState = SpillingKt.nullOutSpilledVariable(key);
        cont.extraState = SpillingKt.nullOutSpilledVariable(ctx);
        cont.auxState = holder;
        cont.count = 1;
    }

    private static HttpStatement buildDownloadStatement(String assetIdHash, String revision) {
        HttpClient client = NebulaRuntime.getHTTP_CLIENT();
        HttpRequestBuilder req = new HttpRequestBuilder();
        HttpRequestKt.url(req, DOWNLOAD_URL);
        UtilsKt.parameter(req, "id", assetIdHash);
        UtilsKt.parameter(req, "revision", revision);
        UtilsKt.header(req, "Authorization", "Bearer " + NebulaClient.INSTANCE.getSessionStatus());
        UtilsKt.header(req, "Cache-Control", "no-store");
        HttpTimeoutKt.timeout(req, (Function1) cfg -> AssetRemoteLoader.configureDownloadTimeout((HttpTimeoutConfig) cfg));
        req.setMethod(HttpMethod.Get);
        return new HttpStatement(req, client);
    }

    static final class GrantRequestContinuation extends ContinuationImpl {
        public Object state;
        public Object secondaryState;
        public Object altState;
        public Object fallbackState;
        public Object result;
        public int count;

        GrantRequestContinuation(Continuation continuation) {
            super(continuation);
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return AssetRemoteLoader.fetchAssetGrant(null, this);
        }
    }

    static final class DownloadRequestContinuation extends ContinuationImpl {
        public Object state;
        public Object secondaryState;
        public Object altState;
        public Object fallbackState;
        public Object extraState;
        public Object auxState;
        public Object result;
        public int count;

        DownloadRequestContinuation(Continuation continuation) {
            super(continuation);
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return AssetRemoteLoader.downloadAndDecryptAsset(null, null, null, null, null, this);
        }
    }

    static final class DownloadStreamTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object state;
        public Object secondaryState;
        public Object extraState;
        public Object auxState;
        public Object deferredState;
        public int count;
        public Object receiver;
        public final byte[] keyBytes;
        public final byte[] contextBytes;
        public final Path filePath;
        public final ObjectRef decryptedRef;

        DownloadStreamTask(
            byte[] keyBytes,
            byte[] contextBytes,
            Path filePath,
            ObjectRef decryptedRef,
            Continuation continuation
        ) {
            super(2, continuation);
            this.keyBytes = keyBytes;
            this.contextBytes = contextBytes;
            this.filePath = filePath;
            this.decryptedRef = decryptedRef;
        }

        @Override
        public final Object invokeSuspend(Object param1) {
            try {
                return this.runStreamStateMachine(param1);
            } catch (IOException ex) {
                this.wipePartialBuffer();
                throw KotlinResultUtils.sneakyThrow(ex);
            } catch (Throwable ex) {
                this.wipePartialBuffer();
                throw ex;
            }
        }

        private void wipePartialBuffer() {
            byte[] partial = (byte[]) this.decryptedRef.element;
            if (partial != null) {
                KotlinStdlib.fillBytes(partial, (byte) 0, 0, 0, 6);
            }
        }

        private Object runStreamStateMachine(Object param1) throws IOException {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            ByteReadChannel channel;
            byte[] header;
            int resumeLabel = this.count;

            switch (resumeLabel) {
                case 0:
                    ResultKt.throwOnFailure(param1);
                    HttpResponse response = (HttpResponse) this.receiver;
                    if (Objects.equals(response.getStatus(), HttpStatusCode.Companion.getConflict())) {
                        return Unit.INSTANCE;
                    }
                    validateHttpResponse(response);
                    this.receiver = null;
                    this.count = 1;
                    Object chObj = HttpResponseKt.bodyAsChannel(response, this);
                    if (chObj == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    channel = (ByteReadChannel) chObj;
                    header = new byte[16];
                    break;
                case 1:
                    ResultKt.throwOnFailure(param1);
                    channel = (ByteReadChannel) param1;
                    header = new byte[16];
                    break;
                case 2:
                    header = (byte[]) this.secondaryState;
                    channel = (ByteReadChannel) this.state;
                    ResultKt.throwOnFailure(param1);
                    break;
                case 3:
                    return this.pumpRemainingChunks(true, param1);
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            return this.readHeaderAndStartPump(channel, header, resumeLabel <= 1);
        }

        private Object readHeaderAndStartPump(ByteReadChannel channel, byte[] header, boolean needsHeaderRead) throws IOException {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            if (needsHeaderRead) {
                this.receiver = null;
                this.state = channel;
                this.secondaryState = header;
                this.count = 2;
                if (KotlinReflectBridge.ByteReadChannelOperationsKt_readFully$default(channel, header, 0, 0, this, 6, null) == coroutineSuspended) {
                    return coroutineSuspended;
                }
            }

            EncryptedAssetCodec.StreamingDecryptor decryptor =
                new EncryptedAssetCodec.StreamingDecryptor(header, this.keyBytes, this.contextBytes);
            byte[] buffer = new byte[STREAM_BUFFER_SIZE];
            OutputStream out = Files.newOutputStream(this.filePath);
            out.write(header);
            this.state = channel;
            this.secondaryState = header;
            this.extraState = decryptor;
            this.auxState = buffer;
            this.deferredState = out;
            return this.pumpRemainingChunks(false, null);
        }

        private Object pumpRemainingChunks(boolean resumingRead, Object resumeValue) throws IOException {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            ByteReadChannel channel = (ByteReadChannel) this.state;
            EncryptedAssetCodec.StreamingDecryptor decryptor = (EncryptedAssetCodec.StreamingDecryptor) this.extraState;
            byte[] buffer = (byte[]) this.auxState;
            OutputStream out = (OutputStream) this.deferredState;
            boolean suspended = false;

            try {
                while (true) {
                    int bytesRead;
                    if (resumingRead) {
                        resumingRead = false;
                        ResultKt.throwOnFailure(resumeValue);
                        bytesRead = ((Number) resumeValue).intValue();
                    } else {
                        JobKt.ensureActive(this.getContext());
                        this.receiver = null;
                        this.count = 3;
                        Object readObj = KotlinReflectBridge.ByteReadChannelOperationsKt_readAvailable$default(
                            channel, buffer, 0, 0, this, 6, null
                        );
                        if (readObj == coroutineSuspended) {
                            suspended = true;
                            return coroutineSuspended;
                        }
                        bytesRead = ((Number) readObj).intValue();
                    }
                    if (bytesRead == -1) {
                        break;
                    }
                    if (bytesRead > 0) {
                        out.write(buffer, 0, bytesRead);
                        decryptor.updateChunk(buffer, bytesRead);
                    }
                }
                closeOutputAndStorePlaintext(out, decryptor);
                out = null;
                return Unit.INSTANCE;
            } finally {
                if (!suspended) {
                    closeStreamResources(out, decryptor);
                }
            }
        }

        private void closeOutputAndStorePlaintext(
            OutputStream out,
            EncryptedAssetCodec.StreamingDecryptor decryptor
        ) throws IOException {
            out.close();
            this.decryptedRef.element = decryptor.finishDecryption();
        }

        private static void closeStreamResources(
            OutputStream out,
            EncryptedAssetCodec.StreamingDecryptor decryptor
        ) throws IOException {
            try {
                if (out != null) {
                    out.close();
                }
            } finally {
                if (decryptor != null) {
                    decryptor.close();
                }
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            DownloadStreamTask task = new DownloadStreamTask(
                this.keyBytes, this.contextBytes, this.filePath, this.decryptedRef, continuation
            );
            task.receiver = obj;
            return task;
        }

        public final Object invokeCoroutine(HttpResponse response, Continuation continuation) {
            return ((DownloadStreamTask) this.create(response, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((HttpResponse) obj, (Continuation) obj2);
        }
    }
}
