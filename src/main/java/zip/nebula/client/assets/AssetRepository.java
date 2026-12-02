package zip.nebula.client.assets;

import io.ktor.client.plugins.HttpTimeoutConfig;
import io.ktor.client.statement.HttpResponse;
import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.Charsets;
import kotlin.text.Regex;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Deferred;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.dto.feature.AssetGrant;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class AssetRepository {
    public static final AssetRepository INSTANCE = new AssetRepository();
    public static final Regex ZA_ZA_PATTERN = new Regex("[A-Za-z0-9_-]+(?:[./][A-Za-z0-9_-]+)*");
    public static final Regex MATCH_PATTERN = new Regex("[a-f0-9]{64}");
    public static final File file = AssetCacheStore.resolveClientDataDirectory();
    public static final File secondaryFile = new File(file, "assets");
    public static final ConcurrentHashMap concurrentMap = new ConcurrentHashMap();

    public final Object executeAsync(String str, Continuation continuation) {
        AssetRepository.DeferredAsyncContinuation cont;
        if (continuation instanceof AssetRepository.DeferredAsyncContinuation existing
            && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            cont = existing;
        } else {
            cont = new AssetRepository.DeferredAsyncContinuation(this, continuation);
        }

        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object obj;
        switch (cont.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                cont.state = SpillingKt.nullOutSpilledVariable(str);
                cont.count = 1;
                obj = this.fetchAssetRemote(str, cont);
                if (obj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                ResultKt.throwOnFailure(result);
                obj = result;
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }

        byte[] byteVals = obj instanceof byte[] bytes ? bytes : new byte[0];
        return new WipingByteArrayInputStream(byteVals);
    }

    public static final Object executeAsync(
        AssetRepository assetRepository,
        String str,
        String str2,
        Path path,
        byte[] byteVals,
        byte[] byteVals2,
        Continuation continuation
    ) {
        return AssetRemoteLoader.downloadAndDecryptAsset(str, str2, path, byteVals, byteVals2, continuation);
    }

    public final boolean matchesMatchPattern(String str) {
        return AssetCacheStore.deleteCachedEntry(secondaryFile, MATCH_PATTERN, str);
    }

    public static final Object executeAsync(AssetRepository assetRepository, String str, Continuation continuation) {
        return AssetRemoteLoader.fetchAssetGrant(str, continuation);
    }

    public static final void updateAssetRepository(AssetRepository assetRepository, HttpResponse httpResponse) {
        AssetRemoteLoader.validateHttpResponse(httpResponse);
    }

    public static final Object executeAsyncSecondary(AssetRepository assetRepository, String str, Continuation continuation) {
        return assetRepository.executeAsyncFallback(str, continuation);
    }

    public static final Object executeAsync(
        AssetRepository assetRepository,
        String str,
        AssetGrant assetGrant,
        Continuation continuation
    ) {
        return assetRepository.executeAsyncAlt(str, assetGrant, continuation);
    }

    public final Object executeAsyncAlt(String str, Function1 callback, Function2 block, Continuation continuation) {
        AssetRepository.SecondaryAsyncContinuation cont;
        if (continuation instanceof AssetRepository.SecondaryAsyncContinuation existing
            && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            cont = existing;
        } else {
            cont = new AssetRepository.SecondaryAsyncContinuation(this, continuation);
        }

        Object stepObj = this.advanceArchiveFetchState(str, callback, block, cont);
        if (stepObj == IntrinsicsKt.getCOROUTINE_SUSPENDED() || stepObj == Unit.INSTANCE) {
            return stepObj;
        }
        Function2 consumer = cont.altState != null ? (Function2) cont.altState : block;
        invokeArchiveConsumer((Pair) stepObj, consumer);
        return Unit.INSTANCE;
    }

    private Object advanceArchiveFetchState(
        String str,
        Function1 callback,
        Function2 block,
        AssetRepository.SecondaryAsyncContinuation cont
    ) {
        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        switch (cont.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                String assetIdHash = this.hashAssetName(str);
                cont.state = SpillingKt.nullOutSpilledVariable(str);
                cont.secondaryState = callback;
                cont.altState = block;
                cont.fallbackState = assetIdHash;
                cont.count = 1;
                Object grantObj = AssetRemoteLoader.fetchAssetGrant(assetIdHash, cont);
                if (grantObj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                return this.resolveArchiveIfUncached(str, assetIdHash, (AssetGrant) grantObj, callback, block, cont);
            case 1:
                String savedHash = (String) cont.fallbackState;
                Function2 savedBlock = (Function2) cont.altState;
                Function1 savedCheck = (Function1) cont.secondaryState;
                String savedName = (String) cont.state;
                ResultKt.throwOnFailure(result);
                return this.resolveArchiveIfUncached(savedName, savedHash, (AssetGrant) result, savedCheck, savedBlock, cont);
            case 2:
                ResultKt.throwOnFailure(result);
                return result;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
    }

    private Object resolveArchiveIfUncached(
        String rawName,
        String assetIdHash,
        AssetGrant grant,
        Function1 cacheCheck,
        Function2 archiveConsumer,
        AssetRepository.SecondaryAsyncContinuation cont
    ) {
        String grantTag = grant.getCacheId() + ":" + grant.getRevision();
        if ((Boolean) cacheCheck.invoke(grantTag)) {
            return Unit.INSTANCE;
        }
        cont.state = SpillingKt.nullOutSpilledVariable(rawName);
        cont.secondaryState = SpillingKt.nullOutSpilledVariable(cacheCheck);
        cont.altState = archiveConsumer;
        cont.fallbackState = SpillingKt.nullOutSpilledVariable(assetIdHash);
        cont.extraState = SpillingKt.nullOutSpilledVariable(grant);
        cont.auxState = SpillingKt.nullOutSpilledVariable(grantTag);
        cont.count = 2;
        return this.executeAsyncAlt(assetIdHash, grant, cont);
    }

    private static void invokeArchiveConsumer(Pair resolvedPair, Function2 block) {
        AssetGrant grant = (AssetGrant) resolvedPair.component1();
        byte[] archiveBytes = (byte[]) resolvedPair.component2();
        Closeable readerCloseable = new AssetArchiveReader(archiveBytes);
        Throwable readerErr = null;
        try {
            AssetArchiveReader reader = (AssetArchiveReader) readerCloseable;
            block.invoke(grant.getCacheId() + ":" + grant.getRevision(), reader);
        } catch (Throwable t) {
            readerErr = t;
            throw t;
        } finally {
            CloseableKt.closeFinally(readerCloseable, readerErr);
        }
    }

    public static final ConcurrentHashMap getConcurrentMap() {
        return concurrentMap;
    }

    private String hashAssetName(String str) {
        if (str.length() > 256 || !ZA_ZA_PATTERN.matches(str)) {
            throw new IllegalArgumentException("Invalid asset name");
        }
        return NebulaRuntime.formatTextSecondary(NebulaRuntime.resolveSHA(str.getBytes(Charsets.UTF_8)));
    }

    public final Deferred prefetchAssetsAsync(CoroutineScope scope, String... strs) {
        return null;
    }

    public static final Unit resolveHttpTimeout(HttpTimeoutConfig httpTimeoutConfig) {
        return AssetRemoteLoader.configureDownloadTimeout(httpTimeoutConfig);
    }

    private Object executeAsyncAlt(String assetIdHash, AssetGrant initialGrant, Continuation continuation) {
        return AssetCacheStore.resolveOrDownloadAsset(secondaryFile, assetIdHash, initialGrant, continuation);
    }

    public final Object executeAsyncAlt(String str, Continuation continuation) {
        try {
            return this.fetchAssetComponentLocal(str, continuation);
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    private Object fetchAssetComponentLocal(String str, Continuation continuation) {
        AssetRepository.AuxiliaryAsyncContinuation cont;
        if (continuation instanceof AssetRepository.AuxiliaryAsyncContinuation existing
            && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            cont = existing;
        } else {
            cont = new AssetRepository.AuxiliaryAsyncContinuation(this, continuation);
        }

        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object obj;
        switch (cont.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                String assetIdHash = this.hashAssetName(str);
                cont.state = SpillingKt.nullOutSpilledVariable(str);
                cont.count = 1;
                obj = invokeWithDefaults(this, assetIdHash, null, cont, 2, null);
                if (obj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                ResultKt.throwOnFailure(result);
                obj = result;
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }

        Pair pair = (Pair) obj;
        AssetGrant grant = (AssetGrant) pair.component1();
        byte[] byteVals = (byte[]) pair.component2();
        return TuplesKt.to(grant.getCacheId(), byteVals);
    }

    public final Object fetchAssetRemote(String str, Continuation continuation) {
        return null;
    }

    public static Object invokeWithDefaults(
        AssetRepository assetRepository,
        String str,
        AssetGrant assetGrant,
        Continuation continuation,
        int idx,
        Object obj
    ) {
        if ((idx & 2) != 0) {
            assetGrant = null;
        }
        return assetRepository.executeAsyncAlt(str, assetGrant, continuation);
    }

    private Object executeAsyncFallback(String str, Continuation continuation) {
        try {
            if (str != null) {
                try (InputStream in = AssetRepository.class.getResourceAsStream("/assets/nebula/audio/" + str)) {
                    if (in != null) {
                        return in.readAllBytes();
                    }
                }
            }
            return this.fetchAudioBytesLocal(str, continuation);
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    private Object fetchAudioBytesLocal(String str, Continuation continuation) {
        AssetRepository.AltAsyncContinuation cont;
        if (continuation instanceof AssetRepository.AltAsyncContinuation existing
            && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            cont = existing;
        } else {
            cont = new AssetRepository.AltAsyncContinuation(this, continuation);
        }

        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object obj;
        switch (cont.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                String assetIdHash = this.hashAssetName(str);
                cont.state = SpillingKt.nullOutSpilledVariable(str);
                cont.count = 1;
                obj = invokeWithDefaults(this, assetIdHash, null, cont, 2, null);
                if (obj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                ResultKt.throwOnFailure(result);
                obj = result;
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        return ((Pair) obj).getSecond();
    }

    private static final class WipingByteArrayInputStream extends ByteArrayInputStream {
        private final byte[] backingBuffer;

        WipingByteArrayInputStream(byte[] buffer) {
            super(buffer);
            this.backingBuffer = buffer;
        }

        @Override
        public void close() {
            if (this.backingBuffer.length > 0) {
                KotlinStdlib.fillBytes(this.backingBuffer, (byte) 0, 0, 0, 6);
            }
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

        public SecondaryAsyncContinuation(AssetRepository this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.executeAsyncAlt(null, null, null, this);
        }
    }

    public static final class AltAsyncContinuation extends ContinuationImpl {
        public Object state;
        public Object result;
        public final AssetRepository this$0;
        public int count;

        public AltAsyncContinuation(AssetRepository this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return AssetRepository.executeAsyncSecondary(this.this$0, null, this);
        }
    }

    public static final class AuxiliaryAsyncContinuation extends ContinuationImpl {
        public Object state;
        public Object result;
        public final AssetRepository this$0;
        public int count;

        public AuxiliaryAsyncContinuation(AssetRepository this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.executeAsyncAlt(null, this);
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
}
