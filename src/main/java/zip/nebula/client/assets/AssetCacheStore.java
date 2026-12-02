package zip.nebula.client.assets;

import java.io.File;
import java.io.IOException;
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
import java.util.concurrent.CancellationException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function2;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.AwaitKt;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.JobKt;
import org.apache.commons.lang3.SystemUtils;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.network.dto.feature.AssetGrant;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

final class AssetCacheStore {
    private static final int MAX_DOWNLOAD_ATTEMPTS = 2;

    private AssetCacheStore() {
    }

    static File resolveClientDataDirectory() {
        if (SystemUtils.IS_OS_WINDOWS) {
            String appData = System.getenv("APPDATA");
            String root = appData != null ? appData : System.getProperty("user.home");
            return new File(root, "NebulaClient");
        }
        if (SystemUtils.IS_OS_MAC) {
            return new File(System.getProperty("user.home"), "Library/Application Support/NebulaClient");
        }
        return new File(System.getProperty("user.home"), ".local/share/NebulaClient");
    }

    static boolean deleteCachedEntry(File cacheDir, Regex hashPattern, String cacheId) {
        if (!hashPattern.matches(cacheId)) {
            return false;
        }
        try {
            return Files.deleteIfExists(FilesKt.resolve(cacheDir, cacheId).toPath());
        } catch (IOException | RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to delete cached asset {}", cacheId, ex);
            return false;
        }
    }

    static void moveAtomicallyWithFallback(Path source, Path target) {
        try {
            try {
                CopyOption[] atomicOpts = new CopyOption[]{StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING};
                Files.move(source, target, atomicOpts);
            } catch (AtomicMoveNotSupportedException ex) {
                CopyOption[] replaceOpts = new CopyOption[]{StandardCopyOption.REPLACE_EXISTING};
                Files.move(source, target, replaceOpts);
            }
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    static Object resolveOrDownloadAsset(
        File cacheDir,
        String assetIdHash,
        AssetGrant initialGrant,
        Continuation continuation
    ) {
        CacheResolveContinuation cont;
        if (continuation instanceof CacheResolveContinuation existing
            && (existing.fallbackCount & Integer.MIN_VALUE) != 0) {
            existing.fallbackCount -= Integer.MIN_VALUE;
            cont = existing;
        } else {
            cont = new CacheResolveContinuation(continuation);
        }

        try {
            return runResolveLoop(cacheDir, assetIdHash, initialGrant, cont);
        } catch (IOException ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    private static Object runResolveLoop(
        File cacheDir,
        String assetIdHash,
        AssetGrant initialGrant,
        CacheResolveContinuation cont
    ) throws IOException {
        ResolveLoopState loop = restoreLoopState(assetIdHash, initialGrant, cont);
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();

        while (loop.attempt < loop.maxAttempts) {
            Object attemptOut = runSingleResolveIteration(cacheDir, loop, cont);
            if (attemptOut == coroutineSuspended) {
                return coroutineSuspended;
            }
            if (attemptOut != null) {
                return attemptOut;
            }
            loop.attempt++;
        }
        throw new IllegalStateException("Asset changed while downloading; retry the launch");
    }

    private static ResolveLoopState restoreLoopState(
        String assetIdHash,
        AssetGrant initialGrant,
        CacheResolveContinuation cont
    ) {
        ResolveLoopState loop = new ResolveLoopState(assetIdHash, initialGrant, MAX_DOWNLOAD_ATTEMPTS, cont.fallbackCount);
        switch (loop.resumeLabel) {
            case 0 -> ResultKt.throwOnFailure(cont.result);
            case 1 -> {
                loop.attempt = cont.secondaryCount;
                loop.maxAttempts = cont.count;
                loop.initialGrant = (AssetGrant) cont.secondaryState;
                loop.assetIdHash = (String) cont.state;
                ResultKt.throwOnFailure(cont.result);
                loop.activeGrant = (AssetGrant) cont.result;
            }
            case 2 -> {
                loop.attempt = cont.secondaryCount;
                loop.maxAttempts = cont.count;
                loop.tempPath = (Path) cont.extendedState;
                loop.cachedPath = (Path) cont.auxState;
                loop.contextBytes = (byte[]) cont.extraState;
                loop.keyBytes = (byte[]) cont.fallbackState;
                loop.activeGrant = (AssetGrant) cont.altState;
                loop.initialGrant = (AssetGrant) cont.secondaryState;
                loop.assetIdHash = (String) cont.state;
            }
            default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        return loop;
    }

    private static Object runSingleResolveIteration(
        File cacheDir,
        ResolveLoopState loop,
        CacheResolveContinuation cont
    ) throws IOException {
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        if (loop.resumeLabel == 0) {
            if (loop.attempt == 0 && loop.initialGrant != null) {
                loop.activeGrant = loop.initialGrant;
            } else {
                saveGrantSuspendState(cont, loop);
                Object grantObj = AssetRemoteLoader.fetchAssetGrant(loop.assetIdHash, cont);
                if (grantObj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                loop.activeGrant = (AssetGrant) grantObj;
            }
        }

        if (loop.resumeLabel != 2) {
            loop.resumeLabel = 0;
            loop.keyBytes = Base64.getDecoder().decode(loop.activeGrant.getKey());
            loop.contextBytes = Base64.getDecoder().decode(loop.activeGrant.getContext());
        }

        boolean suspended = false;
        try {
            if (loop.resumeLabel != 2) {
                Pair cached = tryReadCachedGrant(cacheDir, loop.activeGrant, loop.keyBytes, loop.contextBytes);
                if (cached != null) {
                    return cached;
                }
                loop.cachedPath = FilesKt.resolve(cacheDir, loop.activeGrant.getCacheId()).toPath();
                loop.tempPath = Files.createTempFile(cacheDir.toPath(), "download-", "");
            }
            int currentResume = loop.resumeLabel;
            loop.resumeLabel = 0;
            Object stepOut = executeDownloadAttempt(cont, cont.result, currentResume, loop);
            if (stepOut == coroutineSuspended) {
                suspended = true;
            }
            return stepOut;
        } finally {
            if (!suspended) {
                zeroKeyMaterial(loop.keyBytes, loop.contextBytes);
            }
        }
    }

    private static Object executeDownloadAttempt(
        CacheResolveContinuation cont,
        Object resumeResult,
        int resumeLabel,
        ResolveLoopState loop
    ) throws IOException {
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        boolean suspended = false;
        try {
            byte[] decrypted;
            if (resumeLabel == 2) {
                ResultKt.throwOnFailure(resumeResult);
                decrypted = (byte[]) resumeResult;
            } else {
                saveDownloadSuspendState(cont, loop);
                Object dlObj = AssetRemoteLoader.downloadAndDecryptAsset(
                    loop.assetIdHash, loop.activeGrant.getRevision(), loop.tempPath, loop.keyBytes, loop.contextBytes, cont
                );
                if (dlObj == coroutineSuspended) {
                    suspended = true;
                    return coroutineSuspended;
                }
                decrypted = (byte[]) dlObj;
            }
            if (decrypted == null) {
                return null;
            }
            return finalizeDownloadedAsset(loop.tempPath, loop.cachedPath, loop.activeGrant, decrypted, cont.getContext());
        } finally {
            if (!suspended && loop.tempPath != null) {
                Files.deleteIfExists(loop.tempPath);
            }
        }
    }

    private static Pair tryReadCachedGrant(File cacheDir, AssetGrant grant, byte[] keyBytes, byte[] contextBytes)
        throws IOException {
        Files.createDirectories(cacheDir.toPath());
        Path cachedPath = FilesKt.resolve(cacheDir, grant.getCacheId()).toPath();
        if (!Files.isRegularFile(cachedPath)) {
            return null;
        }
        try {
            byte[] decrypted = EncryptedAssetCodec.INSTANCE.decryptCachedAsset(cachedPath, keyBytes, contextBytes);
            return TuplesKt.to(grant, decrypted);
        } catch (CancellationException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Cached asset {} unreadable; re-downloading", grant.getCacheId(), ex);
            return null;
        }
    }

    private static Pair finalizeDownloadedAsset(
        Path tempPath,
        Path cachedPath,
        AssetGrant grant,
        byte[] decrypted,
        CoroutineContext ctx
    ) {
        try {
            JobKt.ensureActive(ctx);
            moveAtomicallyWithFallback(tempPath, cachedPath);
            return TuplesKt.to(grant, decrypted);
        } catch (Throwable t) {
            Arrays.fill(decrypted, (byte) 0);
            throw t;
        }
    }

    private static void zeroKeyMaterial(byte[] keyBytes, byte[] contextBytes) {
        if (keyBytes != null) {
            Arrays.fill(keyBytes, (byte) 0);
        }
        if (contextBytes != null) {
            Arrays.fill(contextBytes, (byte) 0);
        }
    }

    private static void saveGrantSuspendState(CacheResolveContinuation cont, ResolveLoopState loop) {
        cont.state = loop.assetIdHash;
        cont.secondaryState = loop.initialGrant;
        cont.altState = null;
        cont.fallbackState = null;
        cont.extraState = null;
        cont.auxState = null;
        cont.extendedState = null;
        cont.count = loop.maxAttempts;
        cont.secondaryCount = loop.attempt;
        cont.altCount = loop.attempt;
        cont.fallbackCount = 1;
    }

    private static void saveDownloadSuspendState(CacheResolveContinuation cont, ResolveLoopState loop) {
        cont.state = loop.assetIdHash;
        cont.secondaryState = loop.initialGrant;
        cont.altState = loop.activeGrant;
        cont.fallbackState = loop.keyBytes;
        cont.extraState = loop.contextBytes;
        cont.auxState = loop.cachedPath;
        cont.extendedState = loop.tempPath;
        cont.count = loop.maxAttempts;
        cont.secondaryCount = loop.attempt;
        cont.altCount = loop.attempt;
        cont.fallbackCount = 2;
    }

    private static final class ResolveLoopState {
        String assetIdHash;
        AssetGrant initialGrant;
        AssetGrant activeGrant;
        byte[] keyBytes;
        byte[] contextBytes;
        Path cachedPath;
        Path tempPath;
        int maxAttempts;
        int attempt;
        int resumeLabel;

        ResolveLoopState(String assetIdHash, AssetGrant initialGrant, int maxAttempts, int resumeLabel) {
            this.assetIdHash = assetIdHash;
            this.initialGrant = initialGrant;
            this.maxAttempts = maxAttempts;
            this.resumeLabel = resumeLabel;
        }
    }

    static final class CacheResolveContinuation extends ContinuationImpl {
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
        public int fallbackCount;

        CacheResolveContinuation(Continuation continuation) {
            super(continuation);
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.fallbackCount |= Integer.MIN_VALUE;
            return AssetCacheStore.resolveOrDownloadAsset(AssetRepository.secondaryFile, null, null, this);
        }
    }

    static final class AssetPrefetchTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object state;
        public Object secondaryState;
        public Object altState;
        public int count;
        public int secondaryCount;
        public int label;
        public final String[] textArray;
        public final List items;

        AssetPrefetchTask(String[] textArray, List items, Continuation continuation) {
            super(2, continuation);
            this.textArray = textArray;
            this.items = items;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    if (CoroutineScopeKt.coroutineScope(new ParallelPrefetchScope(this.items, null), this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    return this.awaitPrefetchedEntries(this.textArray, 0, this.textArray.length);
                case 1:
                    ResultKt.throwOnFailure(obj);
                    return this.awaitPrefetchedEntries(this.textArray, 0, this.textArray.length);
                case 2:
                    ResultKt.throwOnFailure(obj);
                    return this.awaitPrefetchedEntries((String[]) this.state, this.count + 1, this.secondaryCount);
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        private Object awaitPrefetchedEntries(String[] names, int startIdx, int length) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            for (int idx = startIdx; idx < length; idx++) {
                String name = names[idx];
                CompletableDeferred deferred = (CompletableDeferred) MapsKt.getValue(AssetRepository.getConcurrentMap(), name);
                this.state = names;
                this.secondaryState = SpillingKt.nullOutSpilledVariable(name);
                this.altState = SpillingKt.nullOutSpilledVariable(name);
                this.count = idx;
                this.secondaryCount = length;
                this.label = 2;
                if (deferred.await(this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
            }
            return Unit.INSTANCE;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AssetPrefetchTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AssetPrefetchTask(this.textArray, this.items, continuation);
        }

        static final class ParallelPrefetchScope extends SuspendLambda implements Function2<Object, Object, Object> {
            public int label;
            public Object receiver;
            public final List items;

            ParallelPrefetchScope(List items, Continuation continuation) {
                super(2, continuation);
                this.items = items;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        CoroutineScope scope = (CoroutineScope) this.receiver;
                        Collection<Object> tasks = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(this.items, 10));
                        for (Object item : this.items) {
                            Pair pair = (Pair) item;
                            String assetName = (String) pair.component1();
                            CompletableDeferred deferred = (CompletableDeferred) pair.component2();
                            tasks.add(CoroutineUtils.async(scope, new SingleAssetRetryTask(deferred, assetName, null)));
                        }
                        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        Object awaited = AwaitKt.awaitAll((Collection) tasks, this);
                        return awaited == coroutineSuspended ? coroutineSuspended : awaited;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        return obj;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
            }

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((ParallelPrefetchScope) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                ParallelPrefetchScope scopeTask = new ParallelPrefetchScope(this.items, continuation);
                scopeTask.receiver = obj;
                return scopeTask;
            }
        }

        static final class SingleAssetRetryTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public int count;
            public Object state;
            public int secondaryCount;
            public final CompletableDeferred deferredResult;
            public final String assetName;

            SingleAssetRetryTask(CompletableDeferred deferredResult, String assetName, Continuation continuation) {
                super(2, continuation);
                this.deferredResult = deferredResult;
                this.assetName = assetName;
            }

            @Override
            public final Object invokeSuspend(Object param1) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                int attempt;

                switch (this.secondaryCount) {
                    case 0:
                        ResultKt.throwOnFailure(param1);
                        attempt = 1;
                        break;
                    case 1:
                        attempt = this.count;
                        CompletableDeferred target = (CompletableDeferred) this.state;
                        try {
                            ResultKt.throwOnFailure(param1);
                            target.complete(param1);
                            return Unit.INSTANCE;
                        } catch (CancellationException ex) {
                            throw ex;
                        } catch (Exception ex) {
                            if (this.scheduleRetryAfterFailure(attempt, ex) == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            attempt++;
                        }
                        break;
                    case 2:
                        attempt = this.count + 1;
                        ResultKt.throwOnFailure(param1);
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }

                return this.attemptLoadLoop(attempt, coroutineSuspended);
            }

            private Object attemptLoadLoop(int attempt, Object coroutineSuspended) {
                while (attempt < 4) {
                    try {
                        this.state = this.deferredResult;
                        this.count = attempt;
                        this.secondaryCount = 1;
                        Object loaded = AssetRepository.executeAsyncSecondary(AssetRepository.INSTANCE, this.assetName, this);
                        if (loaded == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        this.deferredResult.complete(loaded);
                        return Unit.INSTANCE;
                    } catch (CancellationException ex) {
                        throw ex;
                    } catch (Exception ex) {
                        if (this.scheduleRetryAfterFailure(attempt, ex) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        attempt++;
                    }
                }
                return Unit.INSTANCE;
            }

            private Object scheduleRetryAfterFailure(int attempt, Exception ex) {
                if (attempt == 3 || !(ex instanceof IOException)) {
                    throw new IllegalStateException("Failed to load required asset '" + this.assetName + "'.", ex);
                }
                NebulaClient.INSTANCE.getLOGGER().warn("Failed to load asset '{}'; retrying ({}/3).", this.assetName, attempt);
                long delayDuration = DurationKt.toDuration((long) attempt * 1000L, DurationUnit.MILLISECONDS);
                this.state = SpillingKt.nullOutSpilledVariable(ex);
                this.count = attempt;
                this.secondaryCount = 2;
                return KotlinStdlib.delayDuration(delayDuration, this);
            }

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((SingleAssetRetryTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                return new SingleAssetRetryTask(this.deferredResult, this.assetName, continuation);
            }
        }
    }
}
