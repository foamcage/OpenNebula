package zip.nebula.client.assets;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Iterator;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import kotlin.collections.ArraysKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.JvmField;
import dev.obliqa.ObliqaBootstrapGuard;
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
import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.text.Charsets;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.AwaitKt;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.DelayKt;
import kotlinx.coroutines.JobKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.json.Json;
import org.apache.commons.lang3.SystemUtils;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.dto.feature.AssetGrant;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.restoration.LocalAudioAssetInputs;
import zip.nebula.restoration.LocalNativeAssetInputs;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AssetRepository {

    public static final AssetRepository INSTANCE = new AssetRepository();

    public static final Regex ZA_ZA_PATTERN = new Regex("[A-Za-z0-9_-]+(?:[./][A-Za-z0-9_-]+)*");

    public static final Regex MATCH_PATTERN = new Regex("[a-f0-9]{64}");

    public static final File file;

    public static final File secondaryFile;

    public static final ConcurrentHashMap concurrentMap;


    public final Object executeAsync(String str, Continuation continuation) {
        AssetRepository.DeferredAsyncContinuation deferredAsyncContinuation;
        label27: {
            if (continuation instanceof AssetRepository.DeferredAsyncContinuation) {
                deferredAsyncContinuation = (AssetRepository.DeferredAsyncContinuation) continuation;
                if ((deferredAsyncContinuation.count & -2147483648) != 0) {
                    deferredAsyncContinuation.count -= Integer.MIN_VALUE;
                    break label27;
                }
            }
            deferredAsyncContinuation = new AssetRepository.DeferredAsyncContinuation(this, continuation);
        }
        Object result = deferredAsyncContinuation.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object obj;
        switch(deferredAsyncContinuation.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                deferredAsyncContinuation.state = SpillingKt.nullOutSpilledVariable(str);
                deferredAsyncContinuation.count = 1;
                obj = this.fetchAssetRemote(str, deferredAsyncContinuation);
                if (obj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                str = (String) deferredAsyncContinuation.state;
                ResultKt.throwOnFailure(result);
                obj = result;
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        byte[] byteVals = (byte[]) obj;
        return new ByteArrayInputStream(byteVals) {

            public final byte[] backingBuffer;

            {
                Object item = null;
                this.backingBuffer = ((byte[])(item));
            }

            @Override
            public void close() {
                KotlinStdlib.fillBytes(this.backingBuffer, (byte) 0, 0, 0, 6);
            }
        };
    }

    public static final Object executeAsync(AssetRepository assetRepository, String str, String str2, Path path, byte[] byteVals, byte[] byteVals2, Continuation continuation) {
        return assetRepository.executeAsync(str, str2, path, byteVals, byteVals2, continuation);
    }

    public final boolean matchesMatchPattern(String str) {
        if (!MATCH_PATTERN.matches(str)) {
            return false;
        } else {
            Object obj;
            try {
                obj = this;
                obj = KotlinResultUtils.of(Files.deleteIfExists(FilesKt.resolve(secondaryFile, str).toPath()));
            } catch (Throwable throwable) {
                obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            Boolean boolVal = false;
            return (Boolean) (KotlinResultUtils.isFailure(obj) ? boolVal : obj);
        }
    }

    public static final Object executeAsync(AssetRepository assetRepository, String str, Continuation continuation) {
        return assetRepository.executeAsyncSecondary(str, continuation);
    }

    public static final void updateAssetRepository(AssetRepository assetRepository, HttpResponse httpResponse) {
        assetRepository.updateHttpResponse(httpResponse);
    }


    public static final Object executeAsyncSecondary(AssetRepository assetRepository, String str, Continuation continuation) {
        return assetRepository.executeAsyncFallback(str, continuation);
    }

    public static final Object executeAsync(AssetRepository assetRepository, String str, AssetGrant assetGrant, Continuation continuation) {
        return assetRepository.executeAsyncAlt(str, assetGrant, continuation);
    }

    public final Object executeAsyncAlt(String str, Function1 callback, Function2 block, Continuation continuation) {
        AssetRepository.SecondaryAsyncContinuation secondaryAsyncContinuation;
        label85: {
            if (continuation instanceof AssetRepository.SecondaryAsyncContinuation) {
                secondaryAsyncContinuation = (AssetRepository.SecondaryAsyncContinuation) continuation;
                if ((secondaryAsyncContinuation.count & -2147483648) != 0) {
                    secondaryAsyncContinuation.count -= Integer.MIN_VALUE;
                    break label85;
                }
            }
            secondaryAsyncContinuation = new AssetRepository.SecondaryAsyncContinuation(this, continuation);
        }
        Object obj;
        label89: {
            Object result = secondaryAsyncContinuation.result;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            String text2;
            switch(secondaryAsyncContinuation.count) {
                case 0:
                    ResultKt.throwOnFailure(result);
                    text2 = this.extractZaZa(str);
                    secondaryAsyncContinuation.state = SpillingKt.nullOutSpilledVariable(str);
                    secondaryAsyncContinuation.secondaryState = callback;
                    secondaryAsyncContinuation.altState = block;
                    secondaryAsyncContinuation.fallbackState = text2;
                    secondaryAsyncContinuation.count = 1;
                    obj = this.executeAsyncSecondary(text2, secondaryAsyncContinuation);
                    if (obj == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    text2 = (String) secondaryAsyncContinuation.fallbackState;
                    block = (Function2) secondaryAsyncContinuation.altState;
                    callback = (Function1) secondaryAsyncContinuation.secondaryState;
                    str = (String) secondaryAsyncContinuation.state;
                    ResultKt.throwOnFailure(result);
                    obj = result;
                    break;
                case 2:
                    String auxState = (String) secondaryAsyncContinuation.auxState;
                    AssetGrant extraState = (AssetGrant) secondaryAsyncContinuation.extraState;
                    text2 = (String) secondaryAsyncContinuation.fallbackState;
                    block = (Function2) secondaryAsyncContinuation.altState;
                    callback = (Function1) secondaryAsyncContinuation.secondaryState;
                    str = (String) secondaryAsyncContinuation.state;
                    ResultKt.throwOnFailure(result);
                    obj = result;
                    break label89;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            AssetGrant assetGrant = (AssetGrant) obj;
            String text3 = assetGrant.getCacheId() + ":" + assetGrant.getRevision();
            if ((Boolean) callback.invoke(text3)) {
                return Unit.INSTANCE;
            }
            secondaryAsyncContinuation.state = SpillingKt.nullOutSpilledVariable(str);
            secondaryAsyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(callback);
            secondaryAsyncContinuation.altState = block;
            secondaryAsyncContinuation.fallbackState = SpillingKt.nullOutSpilledVariable(text2);
            secondaryAsyncContinuation.extraState = SpillingKt.nullOutSpilledVariable(assetGrant);
            secondaryAsyncContinuation.auxState = SpillingKt.nullOutSpilledVariable(text3);
            secondaryAsyncContinuation.count = 2;
            obj = this.executeAsyncAlt(text2, assetGrant, secondaryAsyncContinuation);
            if (obj == coroutineSuspended) {
                return coroutineSuspended;
            }
        }
        Pair pair = (Pair) obj;
        AssetGrant assetGrant2 = (AssetGrant) pair.component1();
        byte[] byteVals = (byte[]) pair.component2();
        Closeable assetArchiveReader = new AssetArchiveReader(byteVals);
        Throwable ex = null;
        try {
            AssetArchiveReader assetArchiveReader2 = (AssetArchiveReader) assetArchiveReader;
            block.invoke(assetGrant2.getCacheId() + ":" + assetGrant2.getRevision(), assetArchiveReader2);
        } catch (Throwable throwable) {
            ex = throwable;
            throw throwable;
        } finally {
            CloseableKt.closeFinally(assetArchiveReader, ex);
        }
        return Unit.INSTANCE;
    }

    private void updateFilePath(Path path, Path path2) {
      try {
        try {
            CopyOption[] copyOptions = new CopyOption[] { StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING };
            Files.move(path, path2, copyOptions);
        } catch (AtomicMoveNotSupportedException ex) {
            CopyOption[] copyOptions2 = new CopyOption[] { StandardCopyOption.REPLACE_EXISTING };
            Files.move(path, path2, copyOptions2);
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final ConcurrentHashMap getConcurrentMap() {
        return concurrentMap;
    }


    private String extractZaZa(String str) {
        if (str.length() > 256 || !ZA_ZA_PATTERN.matches(str)) {
            String text2 = "Invalid asset name";
            throw new IllegalArgumentException(text2.toString());
        } else {
            return NebulaRuntime.formatTextSecondary(NebulaRuntime.resolveSHA(str.getBytes(Charsets.UTF_8)));
        }
    }

    private void updateHttpResponse(HttpResponse httpResponse) {
        HttpStatusCode status = httpResponse.getStatus();
        int value = status.getValue();
        if (((500 <= value) && (value < 600)) || Objects.equals(status, HttpStatusCode.Companion.getRequestTimeout()) || Objects.equals(status, HttpStatusCode.Companion.getTooManyRequests())) {
            throw KotlinResultUtils.sneakyThrow(new IOException("Asset request failed: HTTP " + status.getValue()));
        } else if (!HttpStatusCodeKt.isSuccess(status)) {
            String str = "Asset request rejected: HTTP " + status.getValue();
            throw new IllegalStateException(str.toString());
        }
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfc8510} ({@code Java_zip_nebula_client_llIIlIIIIIIllIlllIIlllIIIIIIlllIIIIIIIlIIlIlIIllIllIlIIIIIlIIlIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/llIIlIIIIIIllIlllIIlllIIIIIIlllIIIIIIIlIIlIlIIllIllIlIIIIIlIIlIl}
     * @jniSymbol {@code IIllIIIIlIllIlIlIllllIllllllIllllIlIIIlIllIllIlIlIlIlIIllIlIlIIl}
    */
    public final native Deferred prefetchAssetsAsync(CoroutineScope scope, String... strs);

    private Object executeAsyncSecondary(String str, Continuation continuation) {
        AssetRepository.ExtraAsyncContinuation extraAsyncContinuation;
        label54: {
            if (continuation instanceof AssetRepository.ExtraAsyncContinuation) {
                extraAsyncContinuation = (AssetRepository.ExtraAsyncContinuation) continuation;
                if ((extraAsyncContinuation.count & -2147483648) != 0) {
                    extraAsyncContinuation.count -= Integer.MIN_VALUE;
                    break label54;
                }
            }
            extraAsyncContinuation = new AssetRepository.ExtraAsyncContinuation(this, continuation);
        }
        Json json;
        DeserializationStrategy deserializationStrategy;
        Object httpStatement;
        label48: {
            Object result = extraAsyncContinuation.result;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(extraAsyncContinuation.count) {
                case 0:
                    ResultKt.throwOnFailure(result);
                    HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
                    String text2 = "https://api.nebulaclient.net/assets/grant";
                    boolean flag = false;
                    boolean matched = false;
                    HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
                    boolean matched2 = false;
                    HttpRequestKt.url(httpRequestBuilder, text2);
                    boolean matched3 = false;
                    UtilsKt.parameter(httpRequestBuilder, "id", str);
                    UtilsKt.header(httpRequestBuilder, "Authorization", "Bearer " + NebulaClient.INSTANCE.getSessionStatus());
                    UtilsKt.header(httpRequestBuilder, "Cache-Control", "no-store");
                    boolean matched4 = false;
                    httpRequestBuilder.setMethod(HttpMethod.Get);
                    boolean matched5 = false;
                    httpStatement = new HttpStatement(httpRequestBuilder, http_client);
                    extraAsyncContinuation.state = SpillingKt.nullOutSpilledVariable(str);
                    extraAsyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(http_client);
                    extraAsyncContinuation.altState = SpillingKt.nullOutSpilledVariable(text2);
                    extraAsyncContinuation.fallbackState = SpillingKt.nullOutSpilledVariable(http_client);
                    extraAsyncContinuation.extraState = SpillingKt.nullOutSpilledVariable(http_client);
                    extraAsyncContinuation.auxState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                    extraAsyncContinuation.extendedState = SpillingKt.nullOutSpilledVariable(http_client);
                    extraAsyncContinuation.deferredState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                    extraAsyncContinuation.count = 1;
                    httpStatement = ((((HttpStatement) httpStatement).execute(extraAsyncContinuation)));
                    if (httpStatement == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    boolean matched6 = false;
                    boolean matched7 = false;
                    boolean matched8 = false;
                    boolean matched9 = false;
                    HttpRequestBuilder deferredState = (HttpRequestBuilder) extraAsyncContinuation.deferredState;
                    HttpClient extendedState = (HttpClient) extraAsyncContinuation.extendedState;
                    HttpRequestBuilder auxState = (HttpRequestBuilder) extraAsyncContinuation.auxState;
                    HttpClient extraState = (HttpClient) extraAsyncContinuation.extraState;
                    HttpClient fallbackState = (HttpClient) extraAsyncContinuation.fallbackState;
                    String altState = (String) extraAsyncContinuation.altState;
                    HttpClient secondaryState = (HttpClient) extraAsyncContinuation.secondaryState;
                    str = (String) extraAsyncContinuation.state;
                    ResultKt.throwOnFailure(result);
                    httpStatement = ((result));
                    break;
                case 2:
                    deserializationStrategy = (DeserializationStrategy) extraAsyncContinuation.fallbackState;
                    json = (Json) extraAsyncContinuation.altState;
                    HttpResponse secondaryState2 = (HttpResponse) extraAsyncContinuation.secondaryState;
                    str = (String) extraAsyncContinuation.state;
                    ResultKt.throwOnFailure(result);
                    httpStatement = result;
                    break label48;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            Object httpResponse = (httpStatement);
            this.updateHttpResponse(((HttpResponse) httpResponse));
            Json json2 = NebulaRuntime.getJSON();
            deserializationStrategy = AssetGrant.Companion.serializer();
            json = json2;
            extraAsyncContinuation.state = SpillingKt.nullOutSpilledVariable(str);
            extraAsyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(httpResponse);
            extraAsyncContinuation.altState = json;
            extraAsyncContinuation.fallbackState = deserializationStrategy;
            extraAsyncContinuation.extraState = null;
            extraAsyncContinuation.auxState = null;
            extraAsyncContinuation.extendedState = null;
            extraAsyncContinuation.deferredState = null;
            extraAsyncContinuation.count = 2;
            httpStatement = KotlinReflectBridge.HttpResponseKt_bodyAsText$default(((HttpResponse) httpResponse), null, extraAsyncContinuation, 1, null);
            if (httpStatement == coroutineSuspended) {
                return coroutineSuspended;
            }
        }
        Object obj = httpStatement;
        Object item = json.decodeFromString(deserializationStrategy, (String) obj);
        AssetGrant assetGrant = (AssetGrant) item;
        if (assetGrant.getVersion() != 1 || !MATCH_PATTERN.matches(assetGrant.getCacheId())) {
            String text3 = "Invalid asset grant";
            throw new IllegalStateException(text3.toString());
        } else {
            return item;
        }
    }

    // $VF: Handled exception range with multiple entry points by splitting it
    // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
    private Object executeAsync(String str, String str2, Path path, byte[] byteVals, byte[] byteVals2, Continuation continuation) {
        AssetRepository.ExtendedAsyncContinuation extendedAsyncContinuation;
        label55: {
            if (continuation instanceof AssetRepository.ExtendedAsyncContinuation) {
                extendedAsyncContinuation = (AssetRepository.ExtendedAsyncContinuation) continuation;
                if ((extendedAsyncContinuation.count & -2147483648) != 0) {
                    extendedAsyncContinuation.count -= Integer.MIN_VALUE;
                    break label55;
                }
            }
            extendedAsyncContinuation = new AssetRepository.ExtendedAsyncContinuation(this, continuation);
        }
        ObjectRef objectRef;
        Throwable ex;
        label49: {
            Object result = extendedAsyncContinuation.result;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(extendedAsyncContinuation.count) {
                case 0:
                    ResultKt.throwOnFailure(result);
                    objectRef = new ObjectRef();
                    try {
                        HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
                        String text2 = "https://api.nebulaclient.net/assets/download";
                        HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
                        HttpRequestKt.url(httpRequestBuilder, text2);
                        UtilsKt.parameter(httpRequestBuilder, "id", str);
                        UtilsKt.parameter(httpRequestBuilder, "revision", str2);
                        UtilsKt.header(httpRequestBuilder, "Authorization", "Bearer " + NebulaClient.INSTANCE.getSessionStatus());
                        UtilsKt.header(httpRequestBuilder, "Cache-Control", "no-store");
                        HttpTimeoutKt.timeout(httpRequestBuilder, ((kotlin.jvm.functions.Function1) httpTimeoutConfig -> AssetRepository.resolveHttpTimeout((io.ktor.client.plugins.HttpTimeoutConfig) httpTimeoutConfig)));
                        httpRequestBuilder.setMethod(HttpMethod.Get);
                        HttpStatement httpStatement = new HttpStatement(httpRequestBuilder, http_client);
                        Function2 vineflowerDecompilationTask = new AssetRepository.VineflowerDecompilationTask(byteVals, byteVals2, path, objectRef, null);
                        extendedAsyncContinuation.state = SpillingKt.nullOutSpilledVariable(str);
                        extendedAsyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(str2);
                        extendedAsyncContinuation.altState = SpillingKt.nullOutSpilledVariable(path);
                        extendedAsyncContinuation.fallbackState = SpillingKt.nullOutSpilledVariable(byteVals);
                        extendedAsyncContinuation.extraState = SpillingKt.nullOutSpilledVariable(byteVals2);
                        extendedAsyncContinuation.auxState = objectRef;
                        extendedAsyncContinuation.count = 1;
                        ex = (Throwable) httpStatement.execute(vineflowerDecompilationTask, extendedAsyncContinuation);
                    } catch (Throwable throwable) {
                        ex = throwable;
                        break label49;
                    }
                    if (ex == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    objectRef = (ObjectRef) extendedAsyncContinuation.auxState;
                    byteVals2 = (byte[]) extendedAsyncContinuation.extraState;
                    byteVals = (byte[]) extendedAsyncContinuation.fallbackState;
                    path = (Path) extendedAsyncContinuation.altState;
                    str2 = (String) extendedAsyncContinuation.secondaryState;
                    str = (String) extendedAsyncContinuation.state;
                    try {
                        ResultKt.throwOnFailure(result);
                        break;
                    } catch (Throwable throwable2) {
                        ex = throwable2;
                        break label49;
                    }
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            try {
                return objectRef.element;
            } catch (Throwable throwable3) {
                ex = throwable3;
            }
        }
        Throwable ex2 = ex;
        byte[] element = (byte[]) objectRef.element;
        if ((byte[]) objectRef.element != null) {
            KotlinStdlib.fillBytes(element, (byte) 0, 0, 0, 6);
        }
        throw KotlinResultUtils.sneakyThrow(ex2);
    }

    public static final Unit resolveHttpTimeout(HttpTimeoutConfig httpTimeoutConfig) {
        httpTimeoutConfig.setRequestTimeoutMillis(Long.MAX_VALUE);
        httpTimeoutConfig.setSocketTimeoutMillis(30000L);
        return Unit.INSTANCE;
    }

    private Object executeAsyncAlt(String param1, AssetGrant param2, Continuation param3) {
        AssetRepository.FallbackAsyncContinuation cont;
        if (param3 instanceof AssetRepository.FallbackAsyncContinuation
            && (((AssetRepository.FallbackAsyncContinuation) param3).fallbackCount & Integer.MIN_VALUE) != 0) {
            cont = (AssetRepository.FallbackAsyncContinuation) param3;
            cont.fallbackCount -= Integer.MIN_VALUE;
        } else {
            cont = new AssetRepository.FallbackAsyncContinuation(this, param3);
        }

        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int maxAttempts = 2;
        int attempt = 0;
        AssetGrant activeGrant = null;
        byte[] keyBytes = null;
        byte[] contextBytes = null;
        Path cachedPath = null;
        Path tempPath = null;
        int resumeLabel = cont.fallbackCount;

        switch (resumeLabel) {
            case 0:
                ResultKt.throwOnFailure(result);
                break;
            case 1:
                attempt = cont.secondaryCount;
                maxAttempts = cont.count;
                param2 = (AssetGrant) cont.secondaryState;
                param1 = (String) cont.state;
                ResultKt.throwOnFailure(result);
                activeGrant = (AssetGrant) result;
                break;
            case 2:
                attempt = cont.secondaryCount;
                maxAttempts = cont.count;
                tempPath = (Path) cont.extendedState;
                cachedPath = (Path) cont.auxState;
                contextBytes = (byte[]) cont.extraState;
                keyBytes = (byte[]) cont.fallbackState;
                activeGrant = (AssetGrant) cont.altState;
                param2 = (AssetGrant) cont.secondaryState;
                param1 = (String) cont.state;
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }

        try {
            while (attempt < maxAttempts) {
                if (resumeLabel == 0) {
                    if (attempt == 0 && param2 != null) {
                        activeGrant = param2;
                    } else {
                        cont.state = param1;
                        cont.secondaryState = param2;
                        cont.altState = null;
                        cont.fallbackState = null;
                        cont.extraState = null;
                        cont.auxState = null;
                        cont.extendedState = null;
                        cont.count = maxAttempts;
                        cont.secondaryCount = attempt;
                        cont.altCount = attempt;
                        cont.fallbackCount = 1;
                        Object grantObj = this.executeAsyncSecondary(param1, cont);
                        if (grantObj == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        activeGrant = (AssetGrant) grantObj;
                    }
                }

                if (resumeLabel != 2) {
                    resumeLabel = 0;
                    keyBytes = Base64.getDecoder().decode(activeGrant.getKey());
                    contextBytes = Base64.getDecoder().decode(activeGrant.getContext());
                }

                boolean suspended = false;
                try {
                    if (resumeLabel != 2) {
                        Files.createDirectories(secondaryFile.toPath());
                        cachedPath = FilesKt.resolve(secondaryFile, activeGrant.getCacheId()).toPath();
                        if (Files.isRegularFile(cachedPath)) {
                            try {
                                return TuplesKt.to(activeGrant, EncryptedAssetCodec.INSTANCE.resolveInvalidAsset(cachedPath, keyBytes, contextBytes));
                            } catch (CancellationException ex) {
                                throw ex;
                            } catch (Throwable ignored) {
                            }
                        }
                        tempPath = Files.createTempFile(secondaryFile.toPath(), "download-", "");
                    }

                    try {
                        byte[] decrypted;
                        if (resumeLabel == 2) {
                            resumeLabel = 0;
                            ResultKt.throwOnFailure(result);
                            decrypted = (byte[]) result;
                        } else {
                            cont.state = param1;
                            cont.secondaryState = param2;
                            cont.altState = activeGrant;
                            cont.fallbackState = keyBytes;
                            cont.extraState = contextBytes;
                            cont.auxState = cachedPath;
                            cont.extendedState = tempPath;
                            cont.count = maxAttempts;
                            cont.secondaryCount = attempt;
                            cont.altCount = attempt;
                            cont.fallbackCount = 2;
                            Object dlObj = this.executeAsync(param1, activeGrant.getRevision(), tempPath, keyBytes, contextBytes, cont);
                            if (dlObj == coroutineSuspended) {
                                suspended = true;
                                return coroutineSuspended;
                            }
                            decrypted = (byte[]) dlObj;
                        }

                        if (decrypted != null) {
                            try {
                                JobKt.ensureActive(cont.getContext());
                                this.updateFilePath(tempPath, cachedPath);
                                return TuplesKt.to(activeGrant, decrypted);
                            } catch (Throwable t) {
                                Arrays.fill(decrypted, (byte) 0);
                                throw t;
                            }
                        }
                    } finally {
                        if (!suspended && tempPath != null) {
                            Files.deleteIfExists(tempPath);
                        }
                    }
                } finally {
                    if (!suspended) {
                        if (keyBytes != null) {
                            Arrays.fill(keyBytes, (byte) 0);
                        }
                        if (contextBytes != null) {
                            Arrays.fill(contextBytes, (byte) 0);
                        }
                    }
                }

                attempt++;
            }

            throw new IllegalStateException("Asset changed while downloading; retry the launch");
        } catch (IOException ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    public final Object executeAsyncAlt(String str, Continuation continuation) {
      try {
        Object obj = LocalNativeAssetInputs.tryComponent(str);
        return obj != null ? obj : this.fetchAssetComponentLocal(str, continuation);
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    private Object fetchAssetComponentLocal(String str, Continuation continuation) {
        AssetRepository.AuxiliaryAsyncContinuation auxiliaryAsyncContinuation;
        label27: {
            if (continuation instanceof AssetRepository.AuxiliaryAsyncContinuation) {
                auxiliaryAsyncContinuation = (AssetRepository.AuxiliaryAsyncContinuation) continuation;
                if ((auxiliaryAsyncContinuation.count & -2147483648) != 0) {
                    auxiliaryAsyncContinuation.count -= Integer.MIN_VALUE;
                    break label27;
                }
            }
            auxiliaryAsyncContinuation = new AssetRepository.AuxiliaryAsyncContinuation(this, continuation);
        }
        Object result = auxiliaryAsyncContinuation.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object obj;
        switch(auxiliaryAsyncContinuation.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                String text2 = this.extractZaZa(str);
                auxiliaryAsyncContinuation.state = SpillingKt.nullOutSpilledVariable(str);
                auxiliaryAsyncContinuation.count = 1;
                obj = invokeWithDefaults(this, text2, null, auxiliaryAsyncContinuation, 2, null);
                if (obj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                str = (String) auxiliaryAsyncContinuation.state;
                ResultKt.throwOnFailure(result);
                obj = result;
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        Pair pair = (Pair) obj;
        AssetGrant assetGrant = (AssetGrant) pair.component1();
        byte[] byteVals = (byte[]) pair.component2();
        return TuplesKt.to(assetGrant.getCacheId(), byteVals);
    }

    private static final Unit findItems(List list, Throwable ex) {
        if (ex != null) {
            Iterable iterable = list;
            for (Object item : iterable) {
                Pair pair = (Pair) item;
                CompletableDeferred completableDeferred = (CompletableDeferred) pair.component2();
                completableDeferred.completeExceptionally(ex);
            }
        }
        return Unit.INSTANCE;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfc8510} ({@code Java_zip_nebula_client_llIIlIIIIIIllIlllIIlllIIIIIIlllIIIIIIIlIIlIlIIllIllIlIIIIIlIIlIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/llIIlIIIIIIllIlllIIlllIIIIIIlllIIIIIIIlIIlIlIIllIllIlIIIIIlIIlIl}
     * @jniSymbol {@code IIIlIlIlIIlIIlIIllIIIIlIlllIIIllIIlIIIllIlIlIIlllIllIIIIllIIllll}
    */
    public final native Object fetchAssetRemote(String str, Continuation continuation);

    public static Object invokeWithDefaults(AssetRepository assetRepository, String str, AssetGrant assetGrant, Continuation continuation, int idx, Object obj) {
        if ((idx & 2) != 0) {
            assetGrant = null;
        }
        return assetRepository.executeAsyncAlt(str, assetGrant, continuation);
    }

    private Object executeAsyncFallback(String str, Continuation continuation) {
      try {
        Object obj = LocalAudioAssetInputs.tryBytes(str);
        return obj != null ? obj : this.fetchAudioBytesLocal(str, continuation);
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    private Object fetchAudioBytesLocal(String str, Continuation continuation) {
        AssetRepository.AltAsyncContinuation altAsyncContinuation;
        label26: {
            if (continuation instanceof AssetRepository.AltAsyncContinuation) {
                altAsyncContinuation = (AssetRepository.AltAsyncContinuation) continuation;
                if ((altAsyncContinuation.count & -2147483648) != 0) {
                    altAsyncContinuation.count -= Integer.MIN_VALUE;
                    break label26;
                }
            }
            altAsyncContinuation = new AssetRepository.AltAsyncContinuation(this, continuation);
        }
        Object result = altAsyncContinuation.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object obj;
        switch(altAsyncContinuation.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                String text2 = this.extractZaZa(str);
                altAsyncContinuation.state = SpillingKt.nullOutSpilledVariable(str);
                altAsyncContinuation.count = 1;
                obj = invokeWithDefaults(this, text2, null, altAsyncContinuation, 2, null);
                if (obj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                str = (String) altAsyncContinuation.state;
                ResultKt.throwOnFailure(result);
                obj = result;
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        return ((Pair) obj).getSecond();
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        File file2;
        if (SystemUtils.IS_OS_WINDOWS) {
            String str = System.getenv("APPDATA");
            if (str == null) {
                str = System.getProperty("user.home");
            }
            file2 = new File(str, "NebulaClient");
        } else {
            file2 = SystemUtils.IS_OS_MAC ? new File(System.getProperty("user.home"), "Library/Application Support/NebulaClient") : new File(System.getProperty("user.home"), ".local/share/NebulaClient");
        }
        file = file2;
        secondaryFile = new File(file, "assets");
        concurrentMap = new ConcurrentHashMap();
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfc8510}
     * JNI Export: {@code Java_zip_nebula_client_llIIlIIIIIIllIlllIIlllIIIIIIlllIIIIIIIlIIlIlIIllIllIlIIIIIlIIlIl__00024obliqa}
     * Original Class: {@code zip/nebula/client/llIIlIIIIIIllIlllIIlllIIIIIIlllIIIIIIIlIIlIlIIllIllIlIIIIIlIIlIl}
     */
    private static native void $obliqa();

    public static final class AsyncContinuation extends ContinuationImpl {

        public Object state;

        public Object result;

        public final AssetRepository this$0;

        public int count;

        public AsyncContinuation(AssetRepository this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.fetchAssetRemote(null, this);
        }
    }

    public static final class SecondaryAsyncContinuation extends ContinuationImpl {

        public Object state;

        public Object secondaryState;

        public Object altState;

        public Object fallbackState;

        public Object extraState;

        public Object auxState;

        public Object result;

        public final AssetRepository this$0;

        public int count;

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.executeAsyncAlt(null, null, null, this);
        }

        public SecondaryAsyncContinuation(AssetRepository this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }
    }

    public static final class AltAsyncContinuation extends ContinuationImpl {

        public Object state;

        public Object result;

        public final AssetRepository this$0;

        public int count;

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return AssetRepository.executeAsyncSecondary(this.this$0, null, this);
        }

        public AltAsyncContinuation(AssetRepository this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }
    }

    public static final class FallbackAsyncContinuation extends ContinuationImpl {

        public Object state;

        public Object secondaryState;

        public Object altState;

        public Object fallbackState;

        public Object extraState;

        public Object auxState;

        public Object extendedState;

        public int count;

        public int secondaryCount;

        public int altCount;

        public Object result;

        public final AssetRepository this$0;

        public int fallbackCount;

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.fallbackCount |= Integer.MIN_VALUE;
            return AssetRepository.executeAsync(this.this$0, null, null, this);
        }

        public FallbackAsyncContinuation(AssetRepository this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object state;

        public Object secondaryState;

        public Object altState;

        public int count;

        public int secondaryCount;

        public int label;

        public final String[] textArray;

        public final List items;

        // $VF: Irreducible bytecode was duplicated to produce valid code
        @Override
        public final Object invokeSuspend(Object obj) {
            String[] strs;
            int idx;
            int index;
            Object item;
            label32: {
                item = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        Function2 secondaryAsyncTask = new AssetRepository.AsyncTask.SecondaryAsyncTask(this.items, null);
                        Continuation continuation = this;
                        this.label = 1;
                        if (CoroutineScopeKt.coroutineScope(secondaryAsyncTask, continuation) == item) {
                            return item;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        break;
                    case 2:
                        boolean flag = false;
                        boolean matched = false;
                        index = this.secondaryCount;
                        idx = this.count;
                        String altState2 = (String) this.altState;
                        String secondaryState2 = (String) this.secondaryState;
                        strs = (String[]) this.state;
                        ResultKt.throwOnFailure(obj);
                        idx++;
                        break label32;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                strs = this.textArray;
                idx = 0;
                index = strs.length;
            }
            while (idx < index) {
                String str = strs[idx];
                CompletableDeferred value = (CompletableDeferred) MapsKt.getValue(AssetRepository.getConcurrentMap(), str);
                this.state = strs;
                this.secondaryState = SpillingKt.nullOutSpilledVariable(str);
                this.altState = SpillingKt.nullOutSpilledVariable(str);
                this.count = idx;
                this.secondaryCount = index;
                this.label = 2;
                if (value.await(this) == item) {
                    return item;
                }
                idx++;
            }
            return Unit.INSTANCE;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AssetRepository.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(String[] textArray2, List items2, Continuation continuation) {
            super(2, continuation);
            this.textArray = textArray2;
            this.items = items2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AssetRepository.AsyncTask(this.textArray, this.items, continuation);
        }

        public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final List items;

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((AssetRepository.AsyncTask.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                CoroutineScope receiver2 = (CoroutineScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item2;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        Iterable items2 = this.items;
                        boolean flag = false;
                        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));
                        boolean matched = false;
                        for (Object item : items2) {
                            Pair pair = (Pair) item;
                            String str = (String) pair.component1();
                            CompletableDeferred completableDeferred = (CompletableDeferred) pair.component2();
                            list.add(CoroutineUtils.async(receiver2, new AssetRepository.AsyncTask.SecondaryAsyncTask.VineflowerDecompilationTask(completableDeferred, str, null)));
                        }
                        item2 = (List) list;
                        Continuation continuation = this;
                        this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.label = 1;
                        item2 = AwaitKt.awaitAll((Collection) item2, continuation);
                        if (item2 == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        item2 = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                return item2;
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }

            public SecondaryAsyncTask(List items2, Continuation continuation) {
                super(2, continuation);
                this.items = items2;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                AssetRepository.AsyncTask.SecondaryAsyncTask secondaryAsyncTask = new AssetRepository.AsyncTask.SecondaryAsyncTask(this.items, continuation);
                secondaryAsyncTask.receiver = obj;
                return secondaryAsyncTask;
            }

            public static final class VineflowerDecompilationTask extends SuspendLambda implements Function2<Object, Object, Object> {

                public int count;

                public Object state;

                public int secondaryCount;

                public final CompletableDeferred deferredResult;

                public final String text;

                @Override
                public final Object invokeSuspend(Object param1) {
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    int attempt;
                    CompletableDeferred target;
                    Object loaded;
                    switch (this.secondaryCount) {
                        case 0:
                            ResultKt.throwOnFailure(param1);
                            attempt = 1;
                            break;
                        case 1:
                            attempt = this.count;
                            target = (CompletableDeferred) this.state;
                            try {
                                ResultKt.throwOnFailure(param1);
                                loaded = param1;
                                target.complete(loaded);
                                return Unit.INSTANCE;
                            } catch (CancellationException cancellationException) {
                                throw cancellationException;
                            } catch (Exception ex) {
                                if (attempt == 3 || !(ex instanceof IOException)) {
                                    throw new IllegalStateException("Failed to load required asset '" + this.text + "'.", ex);
                                }
                                NebulaClient.INSTANCE.getLOGGER().warn("Failed to load asset '" + this.text + "'; retrying (" + attempt + "/3).");
                                long delayDuration = DurationKt.toDuration((long) attempt * 1000L, DurationUnit.MILLISECONDS);
                                this.state = SpillingKt.nullOutSpilledVariable(ex);
                                this.count = attempt;
                                this.secondaryCount = 2;
                                if (KotlinStdlib.delayDuration(delayDuration, this) == coroutineSuspended) {
                                    return coroutineSuspended;
                                }
                                attempt++;
                            }
                            break;
                        case 2:
                            attempt = this.count;
                            ResultKt.throwOnFailure(param1);
                            attempt++;
                            break;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    while (attempt < 4) {
                        try {
                            target = this.deferredResult;
                            this.state = target;
                            this.count = attempt;
                            this.secondaryCount = 1;
                            loaded = AssetRepository.executeAsyncSecondary(AssetRepository.INSTANCE, this.text, this);
                            if (loaded == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            target.complete(loaded);
                            return Unit.INSTANCE;
                        } catch (CancellationException cancellationException) {
                            throw cancellationException;
                        } catch (Exception ex) {
                            if (attempt == 3 || !(ex instanceof IOException)) {
                                throw new IllegalStateException("Failed to load required asset '" + this.text + "'.", ex);
                            }
                            NebulaClient.INSTANCE.getLOGGER().warn("Failed to load asset '" + this.text + "'; retrying (" + attempt + "/3).");
                            long delayDuration = DurationKt.toDuration((long) attempt * 1000L, DurationUnit.MILLISECONDS);
                            this.state = SpillingKt.nullOutSpilledVariable(ex);
                            this.count = attempt;
                            this.secondaryCount = 2;
                            if (KotlinStdlib.delayDuration(delayDuration, this) == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            attempt++;
                        }
                    }
                    return Unit.INSTANCE;
                }

                @Override
                public Object invoke(Object obj, Object obj2) {
                    return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
                }

                public VineflowerDecompilationTask(CompletableDeferred deferredResult2, String text2, Continuation continuation) {
                    super(2, continuation);
                    this.deferredResult = deferredResult2;
                    this.text = text2;
                }

                @Override
                public final Continuation create(Object obj, Continuation continuation) {
                    return new AssetRepository.AsyncTask.SecondaryAsyncTask.VineflowerDecompilationTask(this.deferredResult, this.text, continuation);
                }

                public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                    return ((AssetRepository.AsyncTask.SecondaryAsyncTask.VineflowerDecompilationTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
                }
            }
        }
    }

    public static final class ExtraAsyncContinuation extends ContinuationImpl {

        public Object state;

        public Object secondaryState;

        public Object altState;

        public Object fallbackState;

        public Object extraState;

        public Object auxState;

        public Object extendedState;

        public Object deferredState;

        public Object result;

        public final AssetRepository this$0;

        public int count;

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return AssetRepository.executeAsync(this.this$0, null, this);
        }

        public ExtraAsyncContinuation(AssetRepository this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }
    }

    public static final class AuxiliaryAsyncContinuation extends ContinuationImpl {

        public Object state;

        public Object result;

        public final AssetRepository this$0;

        public int count;

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.executeAsyncAlt(null, this);
        }

        public AuxiliaryAsyncContinuation(AssetRepository this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }
    }

    public static final class ExtendedAsyncContinuation extends ContinuationImpl {

        public Object state;

        public Object secondaryState;

        public Object altState;

        public Object fallbackState;

        public Object extraState;

        public Object auxState;

        public Object result;

        public final AssetRepository this$0;

        public int count;

        public ExtendedAsyncContinuation(AssetRepository this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return AssetRepository.executeAsync(this.this$0, null, null, null, null, null, this);
        }
    }

    public static final class VineflowerDecompilationTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object state;

        public Object secondaryState;

        public Object altState;

        public Object fallbackState;

        public Object extraState;

        public Object auxState;

        public Object extendedState;

        public Object deferredState;

        public int count;

        public Object receiver;

        public final byte[] codeArray;

        public final byte[] secondaryCodeArray;

        public final Path filePath;

        public final ObjectRef objectRef;

        public VineflowerDecompilationTask(byte[] codeArray2, byte[] secondaryCodeArray2, Path filePath2, ObjectRef objectRef2, Continuation continuation) {
            super(2, continuation);
            this.codeArray = codeArray2;
            this.secondaryCodeArray = secondaryCodeArray2;
            this.filePath = filePath2;
            this.objectRef = objectRef2;
        }

        @Override
        public final Object invokeSuspend(Object param1) {
            HttpResponse response = (HttpResponse) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            ByteReadChannel channel = null;
            byte[] header = null;
            EncryptedAssetCodec.AssetIs decryptor = null;
            byte[] buffer = null;
            OutputStream out = null;
            int resumeLabel = this.count;

            try {
                switch (resumeLabel) {
                    case 0:
                        ResultKt.throwOnFailure(param1);
                        if (Objects.equals(response.getStatus(), HttpStatusCode.Companion.getConflict())) {
                            return Unit.INSTANCE;
                        }
                        AssetRepository.updateAssetRepository(AssetRepository.INSTANCE, response);
                        this.receiver = null;
                        this.count = 1;
                        Object chObj = HttpResponseKt.bodyAsChannel(response, this);
                        if (chObj == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        channel = (ByteReadChannel) chObj;
                        break;
                    case 1:
                        ResultKt.throwOnFailure(param1);
                        channel = (ByteReadChannel) param1;
                        break;
                    case 2:
                        header = (byte[]) this.secondaryState;
                        channel = (ByteReadChannel) this.state;
                        ResultKt.throwOnFailure(param1);
                        break;
                    case 3:
                        out = (OutputStream) this.deferredState;
                        buffer = (byte[]) this.auxState;
                        decryptor = (EncryptedAssetCodec.AssetIs) this.extraState;
                        header = (byte[]) this.secondaryState;
                        channel = (ByteReadChannel) this.state;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }

                if (resumeLabel <= 1) {
                    header = new byte[16];
                    this.receiver = null;
                    this.state = channel;
                    this.secondaryState = header;
                    this.count = 2;
                    if (KotlinReflectBridge.ByteReadChannelOperationsKt_readFully$default(channel, header, 0, 0, this, 6, null) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }

                if (resumeLabel != 3) {
                    decryptor = new EncryptedAssetCodec.AssetIs(header, this.codeArray, this.secondaryCodeArray);
                    buffer = new byte[65536];
                    out = Files.newOutputStream(this.filePath);
                    out.write(header);
                }

                boolean suspended = false;
                try {
                    try {
                        while (true) {
                            int n;
                            if (resumeLabel == 3) {
                                resumeLabel = 0;
                                ResultKt.throwOnFailure(param1);
                                n = ((Number) param1).intValue();
                            } else {
                                JobKt.ensureActive(this.getContext());
                                this.receiver = null;
                                this.state = channel;
                                this.secondaryState = header;
                                this.altState = decryptor;
                                this.fallbackState = this.objectRef;
                                this.extraState = decryptor;
                                this.auxState = buffer;
                                this.extendedState = out;
                                this.deferredState = out;
                                this.count = 3;
                                Object readObj = KotlinReflectBridge.ByteReadChannelOperationsKt_readAvailable$default(channel, buffer, 0, 0, this, 6, null);
                                if (readObj == coroutineSuspended) {
                                    suspended = true;
                                    return coroutineSuspended;
                                }
                                n = ((Number) readObj).intValue();
                            }
                            if (n == -1) {
                                break;
                            }
                            if (n != 0) {
                                out.write(buffer, 0, n);
                                decryptor.processByte(buffer, n);
                            }
                        }
                    } finally {
                        if (!suspended && out != null) {
                            out.close();
                        }
                    }
                    this.objectRef.element = decryptor.getTruncatedAsset();
                } finally {
                    if (!suspended && decryptor != null) {
                        decryptor.close();
                    }
                }

                return Unit.INSTANCE;
            } catch (IOException ex) {
                throw KotlinResultUtils.sneakyThrow(ex);
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            AssetRepository.VineflowerDecompilationTask vineflowerDecompilationTask = new AssetRepository.VineflowerDecompilationTask(this.codeArray, this.secondaryCodeArray, this.filePath, this.objectRef, continuation);
            vineflowerDecompilationTask.receiver = obj;
            return vineflowerDecompilationTask;
        }

        public final Object invokeCoroutine(HttpResponse httpResponse, Continuation continuation) {
            return ((AssetRepository.VineflowerDecompilationTask) this.create(httpResponse, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((HttpResponse) obj, (Continuation) obj2);
        }
    }

    public static final class DeferredAsyncContinuation extends ContinuationImpl {

        public Object state;

        public Object result;

        public final AssetRepository this$0;

        public int count;

        public DeferredAsyncContinuation(AssetRepository this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.executeAsync(null, this);
        }
    }

    public static final class EncryptedAssetCodec {
       public static final EncryptedAssetCodec INSTANCE = new EncryptedAssetCodec();
       public static final byte[] FLAG_BYTE_ARRAY;

       public final byte[] resolveInvalidAsset(Path path, byte[] byteVals, byte[] byteVals2) {
          try {
          if (byteVals.length != 32) {
             String str = "Invalid asset key";
             throw new IllegalArgumentException(str.toString());
          } else {
             long count = Files.size(path);
             if (count < 32L) {
                String text2 = "Invalid asset envelope";
                throw new IllegalArgumentException(text2.toString());
             } else {
                Closeable closeable = Files.newInputStream(path);
                Throwable ex = null;

                byte[] byteVals3;
                try {
                   InputStream inputStream = (InputStream)closeable;
                   byte[] byteVals4 = inputStream.readNBytes(16);
                   Cipher cipher = INSTANCE.resolveInvalidAssetAlt(byteVals4, byteVals, byteVals2);
                   byte[] byteVals5 = new byte[Math.toIntExact(count - (long)16)];
                   if (inputStream.readNBytes(byteVals5, 0, byteVals5.length) != byteVals5.length || inputStream.read() != -1) {
                      String text3 = "Asset changed while reading";
                      throw new IllegalArgumentException(text3.toString());
                   }

                   byte[] byteVals6 = new byte[byteVals5.length - 16];

                   byte[] byteVals7;
                   try {
                      int idx = cipher.doFinal(byteVals5, 0, byteVals5.length, byteVals6, 0);
                      if (idx != byteVals6.length) {
                         String text4 = "Invalid asset length";
                         throw new IllegalStateException(text4.toString());
                      }

                      byteVals7 = byteVals6;
                   } catch (Throwable throwable) {
                      KotlinStdlib.fillBytes(byteVals6, (byte)0, 0, 0, 6);
                      throw throwable;
                   }

                   byteVals3 = byteVals7;
                } catch (Throwable throwable2) {
                   ex = throwable2;
                   throw throwable2;
                } finally {
                   CloseableKt.closeFinally(closeable, ex);
                }

                return byteVals3;
             }
          }

          } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
       }

       static {
          byte[] byteVals = new byte[]{78, 65, 83, 49};
          FLAG_BYTE_ARRAY = byteVals;
       }

       public static final Cipher resolveCipher(EncryptedAssetCodec encryptedAssetCodec, byte[] byteVals, byte[] byteVals2, byte[] byteVals3) {
          return encryptedAssetCodec.resolveInvalidAssetAlt(byteVals, byteVals2, byteVals3);
       }

       private Cipher resolveInvalidAssetAlt(byte[] byteVals, byte[] byteVals2, byte[] byteVals3) {
          try {
          if (byteVals2.length != 32) {
             String str = "Invalid asset key";
             throw new IllegalArgumentException(str.toString());
          } else {
             boolean flag;
             label57: {
                if (byteVals.length == 16) {
                   Iterable indices = ArraysKt.getIndices(FLAG_BYTE_ARRAY);
                   if (indices instanceof Collection && ((Collection)indices).isEmpty()) {
                      flag = true;
                   } else {
                      label66: {
                         Iterator it = indices.iterator();

                         while (it.hasNext()) {
                            int idx = ((IntIterator)it).nextInt();
                            if (byteVals[idx] != FLAG_BYTE_ARRAY[idx]) {
                               flag = false;
                               break label66;
                            }
                         }

                         flag = true;
                      }
                   }

                   if (flag) {
                      flag = true;
                      break label57;
                   }
                }

                flag = false;
             }

             if (!flag) {
                String text2 = "Invalid asset envelope";
                throw new IllegalArgumentException(text2.toString());
             } else {
                Cipher instance = Cipher.getInstance("AES/GCM/NoPadding");
                instance.init(2, new SecretKeySpec(byteVals2, "AES"), new GCMParameterSpec(128, byteVals, 4, 12));
                instance.updateAAD(byteVals3);
                return instance;
             }
          }

          } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
       }

       public static final class AssetIs implements Closeable {
          public final Cipher cipher;
          public long timestamp;
          public final EncryptedAssetCodec.AssetIs.Holder nestedState;

          public AssetIs(byte[] byteVals, byte[] byteVals2, byte[] byteVals3) {
             this.cipher = EncryptedAssetCodec.resolveCipher(EncryptedAssetCodec.INSTANCE, byteVals, byteVals2, byteVals3);
             this.nestedState = new EncryptedAssetCodec.AssetIs.Holder();
          }

          public final void processByte(byte[] byteVals, int idx) {
          try {
             this.timestamp += (long)idx;
             if (this.timestamp > 2147483647L) {
                String str = "Asset is too large";
                throw new IllegalArgumentException(str.toString());
             } else {
                byte[] byteVals2 = this.cipher.update(byteVals, 0, idx);
                if (byteVals2 != null) {
                   byte[] byteVals3 = byteVals2;

                   try {
                      this.nestedState.write(byteVals3);
                   } finally {
                      KotlinStdlib.fillBytes(byteVals3, (byte)0, 0, 0, 6);
                   }
                }
             }

          } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
       }

          public final byte[] getTruncatedAsset() {
          try {
             if (this.timestamp < 16L) {
                String str = "Truncated asset";
                throw new IllegalArgumentException(str.toString());
             } else {
                byte[] byteVals = this.cipher.doFinal();
                if (this.nestedState.size() == 0) {
                   return byteVals;
                } else {
                   byte[] byteVals2;
                   try {
                      this.nestedState.write(byteVals);
                      byteVals2 = this.nestedState.toByteArray();
                   } finally {
                      KotlinStdlib.fillBytes(byteVals, (byte)0, 0, 0, 6);
                   }

                   return byteVals2;
                }
             }

          } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
       }

          @Override
          public void close() {
             this.nestedState.close();
          }

          public static final class Holder extends ByteArrayOutputStream {
             public Holder() {
                super(0);
             }

             @Override
             public void close() {
                KotlinStdlib.fillBytes(this.buf, (byte)0, 0, 0, 6);
                this.reset();
             }
          }
       }
    }
}
