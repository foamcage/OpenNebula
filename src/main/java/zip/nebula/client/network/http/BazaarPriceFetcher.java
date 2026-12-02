package zip.nebula.client.network.http;

import com.github.benmanes.caffeine.cache.Cache;
import io.ktor.client.HttpClient;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.UtilsKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.ContentType.Application;
import io.ktor.http.HttpMessagePropertiesKt;
import io.ktor.http.HttpMethod;
import io.ktor.http.HttpStatusCodeKt;
import io.ktor.http.content.NullBody;
import io.ktor.http.content.OutgoingContent;
import io.ktor.util.reflect.TypeInfo;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Reflection;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Deferred;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.json.Json;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.HypixelItemNbtParser;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class BazaarPriceFetcher {
    private static final String ITEM_PRICES_URL = "https://api.nebulaclient.net/hypixel/prices/items";

    private BazaarPriceFetcher() {
    }

    static Object executeBazaarAsync(BazaarPriceService service, Continuation continuation) {
        AltAsyncContinuation cont = unwrapAltContinuation(service, continuation);
        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object obj;
        switch (cont.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                cont.count = 1;
                obj = BazaarPriceService.entry.executeAsync(cont);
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
        return Boolean.valueOf(obj != null);
    }

    static Object executeLowestBinAsync(BazaarPriceService service, Continuation continuation) {
        SecondaryAsyncContinuation cont = unwrapSecondaryContinuation(service, continuation);
        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object obj;
        switch (cont.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                cont.count = 1;
                obj = BazaarPriceService.secondaryEntry.executeAsync(cont);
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
        return Boolean.valueOf(obj != null);
    }

    static Object executeBothAsync(Continuation continuation) {
        return CoroutineScopeKt.coroutineScope(new AsyncTask(null), continuation);
    }

    static Object executeBatchAsync(BazaarPriceService service, List items, Continuation continuation) {
        FallbackAsyncContinuation cont = unwrapFallbackContinuation(service, continuation);
        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        List resolvedKeys;
        List missingKeys;
        Iterator chunkIterator;
        Iterator pairIterator;

        switch (cont.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                resolvedKeys = resolveItemKeys(items);
                missingKeys = filterUncachedKeys(resolvedKeys, BazaarPriceService.cache);
                chunkIterator = CollectionsKt.chunked(missingKeys, 100).iterator();
                if (!chunkIterator.hasNext()) {
                    return lookupCachedSnapshots(resolvedKeys, BazaarPriceService.cache);
                }
                List firstChunk = (List) chunkIterator.next();
                saveBatchState(cont, items, resolvedKeys, missingKeys, chunkIterator, firstChunk);
                Object firstBatch = fetchItemPricesAsync(service, firstChunk, cont);
                if (firstBatch == coroutineSuspended) {
                    return coroutineSuspended;
                }
                pairIterator = CollectionsKt.zip(firstChunk, (List) firstBatch).iterator();
                break;
            case 1:
                List activeChunk = (List) cont.extraState;
                chunkIterator = (Iterator) cont.fallbackState;
                missingKeys = (List) cont.altState;
                resolvedKeys = (List) cont.secondaryState;
                items = (List) cont.state;
                ResultKt.throwOnFailure(result);
                pairIterator = CollectionsKt.zip(activeChunk, (List) result).iterator();
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }

        while (true) {
            cacheBatchResults(pairIterator, BazaarPriceService.cache);
            if (!chunkIterator.hasNext()) {
                return lookupCachedSnapshots(resolvedKeys, BazaarPriceService.cache);
            }
            List nextChunk = (List) chunkIterator.next();
            saveBatchState(cont, items, resolvedKeys, missingKeys, chunkIterator, nextChunk);
            Object nextBatch = fetchItemPricesAsync(service, nextChunk, cont);
            if (nextBatch == coroutineSuspended) {
                return coroutineSuspended;
            }
            pairIterator = CollectionsKt.zip(nextChunk, (List) nextBatch).iterator();
        }
    }

    static Object fetchItemPricesAsync(BazaarPriceService service, List itemKeys, Continuation continuation) {
        AsyncContinuation cont = unwrapFetchContinuation(service, continuation);
        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Json json;
        DeserializationStrategy deserializationStrategy;
        Object bodyTextObj;

        if (cont.count == 2) {
            deserializationStrategy = (DeserializationStrategy) cont.fallbackState;
            json = (Json) cont.altState;
            itemKeys = (List) cont.state;
            ResultKt.throwOnFailure(result);
            bodyTextObj = result;
        } else {
            Object responseObj;
            if (cont.count == 0) {
                ResultKt.throwOnFailure(result);
                HttpClient httpClient = NebulaRuntime.getHTTP_CLIENT();
                HttpRequestBuilder requestBuilder = buildItemPricesRequest(itemKeys);
                HttpStatement statement = new HttpStatement(requestBuilder, httpClient);
                cont.state = itemKeys;
                cont.secondaryState = SpillingKt.nullOutSpilledVariable(httpClient);
                cont.altState = SpillingKt.nullOutSpilledVariable(ITEM_PRICES_URL);
                cont.fallbackState = SpillingKt.nullOutSpilledVariable(httpClient);
                cont.extraState = SpillingKt.nullOutSpilledVariable(requestBuilder);
                cont.auxState = SpillingKt.nullOutSpilledVariable(httpClient);
                cont.extendedState = SpillingKt.nullOutSpilledVariable(requestBuilder);
                cont.count = 1;
                responseObj = statement.execute(cont);
                if (responseObj == coroutineSuspended) {
                    return coroutineSuspended;
                }
            } else if (cont.count == 1) {
                itemKeys = (List) cont.state;
                ResultKt.throwOnFailure(result);
                responseObj = result;
            } else {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            HttpResponse httpResponse = (HttpResponse) responseObj;
            if (!HttpStatusCodeKt.isSuccess(httpResponse.getStatus())) {
                throw new IllegalStateException("HTTP " + httpResponse.getStatus().getValue());
            }

            json = NebulaRuntime.getJSON();
            deserializationStrategy = BuiltinSerializersKt.ListSerializer(
                BuiltinSerializersKt.getNullable(BazaarItemMetadataDtos.SecondaryHelper.COMPANION.createSerializer())
            );
            cont.state = itemKeys;
            cont.secondaryState = SpillingKt.nullOutSpilledVariable(httpResponse);
            cont.altState = json;
            cont.fallbackState = deserializationStrategy;
            cont.extraState = null;
            cont.auxState = null;
            cont.extendedState = null;
            cont.count = 2;
            bodyTextObj = KotlinReflectBridge.HttpResponseKt_bodyAsText$default(httpResponse, null, cont, 1, null);
            if (bodyTextObj == coroutineSuspended) {
                return coroutineSuspended;
            }
        }

        List decodedList = (List) json.decodeFromString(deserializationStrategy, (String) bodyTextObj);
        if (decodedList.size() != itemKeys.size()) {
            throw new IllegalStateException(decodedList.size() + " values for " + itemKeys.size() + " items");
        }
        return decodedList;
    }

    private static HttpRequestBuilder buildItemPricesRequest(List itemKeys) {
        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
        requestBuilder.setMethod(HttpMethod.Post);
        HttpRequestKt.url(requestBuilder, ITEM_PRICES_URL);
        String sessionStatus = NebulaClient.INSTANCE.getSessionStatus();
        UtilsKt.bearerAuth(requestBuilder, sessionStatus != null ? sessionStatus : "");
        HttpMessagePropertiesKt.contentType(requestBuilder, Application.INSTANCE.getJson());

        SerializationStrategy listSerializer = BuiltinSerializersKt.ListSerializer(
            BuiltinSerializersKt.serializer(StringCompanionObject.INSTANCE)
        );
        Object encodedBody = NebulaRuntime.getJSON().encodeToString(listSerializer, itemKeys);
        applyStringRequestBody(requestBuilder, encodedBody);
        requestBuilder.setMethod(HttpMethod.Post);
        return requestBuilder;
    }

    private static void applyStringRequestBody(HttpRequestBuilder requestBuilder, Object encodedBody) {
        if (encodedBody == null) {
            requestBuilder.setBody(NullBody.INSTANCE);
            requestBuilder.setBodyType(resolveStringTypeInfo());
            return;
        }
        requestBuilder.setBody(encodedBody);
        if (encodedBody instanceof OutgoingContent) {
            requestBuilder.setBodyType(null);
        } else {
            requestBuilder.setBodyType(resolveStringTypeInfo());
        }
    }

    private static TypeInfo resolveStringTypeInfo() {
        KClass kClass = Reflection.getOrCreateKotlinClass(String.class);
        KType kType;
        try {
            kType = Reflection.typeOf(String.class);
        } catch (Throwable ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to resolve Kotlin KType for String", ex);
            kType = null;
        }
        return new TypeInfo(kClass, false, kType);
    }

    private static List<String> resolveItemKeys(List items) {
        List<String> keys = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(items, 10));
        for (Object item : items) {
            ItemStack stack = (ItemStack) item;
            CompoundTag tag = SkyBlockItemUtils.resolveCompoundTag(stack);
            String key = tag != null
                ? HypixelItemNbtParser.resolveCount(tag.copy(), stack.getCount(), stack.getHoverName().getString())
                : null;
            keys.add(key);
        }
        return keys;
    }

    private static List<String> filterUncachedKeys(List<String> resolvedKeys, Cache cache) {
        List<String> missing = new ArrayList<>();
        for (Object keyObj : CollectionsKt.distinct(CollectionsKt.filterNotNull(resolvedKeys))) {
            String key = (String) keyObj;
            if (cache.getIfPresent(key) == null) {
                missing.add(key);
            }
        }
        return missing;
    }

    private static List<BazaarPriceService.SecondaryStateSnapshot> lookupCachedSnapshots(List resolvedKeys, Cache cache) {
        List<BazaarPriceService.SecondaryStateSnapshot> snapshots = new ArrayList<>(
            CollectionsKt.collectionSizeOrDefault(resolvedKeys, 10)
        );
        for (Object keyObj : resolvedKeys) {
            String key = (String) keyObj;
            BazaarPriceService.SecondaryStateSnapshot snapshot = null;
            if (key != null) {
                BazaarPriceDtos.Entry cached = (BazaarPriceDtos.Entry) cache.getIfPresent(key);
                if (cached != null) {
                    snapshot = cached.getEntry();
                }
            }
            snapshots.add(snapshot);
        }
        return snapshots;
    }

    @SuppressWarnings("unchecked")
    private static void cacheBatchResults(Iterator pairIterator, Cache cache) {
        while (pairIterator.hasNext()) {
            Pair pair = (Pair) pairIterator.next();
            String key = (String) pair.component1();
            BazaarItemMetadataDtos.SecondaryHelper dto = (BazaarItemMetadataDtos.SecondaryHelper) pair.component2();
            BazaarPriceService.SecondaryStateSnapshot snapshot = dto != null
                ? new BazaarPriceService.SecondaryStateSnapshot(
                    dto.getItemId(),
                    dto.getEstimate(),
                    dto.getPrice(),
                    dto.getLbin(),
                    dto.getExactVolume(),
                    dto.isConfident(),
                    dto.getLbinAuctionId()
                )
                : null;
            cache.put(key, new BazaarPriceDtos.Entry(snapshot));
        }
    }

    private static void saveBatchState(
        FallbackAsyncContinuation cont,
        List items,
        List resolvedKeys,
        List missingKeys,
        Iterator chunkIterator,
        List activeChunk
    ) {
        cont.state = SpillingKt.nullOutSpilledVariable(items);
        cont.secondaryState = resolvedKeys;
        cont.altState = SpillingKt.nullOutSpilledVariable(missingKeys);
        cont.fallbackState = chunkIterator;
        cont.extraState = activeChunk;
        cont.count = 1;
    }

    private static AltAsyncContinuation unwrapAltContinuation(BazaarPriceService service, Continuation continuation) {
        if (continuation instanceof AltAsyncContinuation existing && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            return existing;
        }
        return new AltAsyncContinuation(service, continuation);
    }

    private static SecondaryAsyncContinuation unwrapSecondaryContinuation(
        BazaarPriceService service,
        Continuation continuation
    ) {
        if (continuation instanceof SecondaryAsyncContinuation existing && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            return existing;
        }
        return new SecondaryAsyncContinuation(service, continuation);
    }

    private static FallbackAsyncContinuation unwrapFallbackContinuation(
        BazaarPriceService service,
        Continuation continuation
    ) {
        if (continuation instanceof FallbackAsyncContinuation existing && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            return existing;
        }
        return new FallbackAsyncContinuation(service, continuation);
    }

    private static AsyncContinuation unwrapFetchContinuation(BazaarPriceService service, Continuation continuation) {
        if (continuation instanceof AsyncContinuation existing && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            return existing;
        }
        return new AsyncContinuation(service, continuation);
    }

    public static final class AsyncContinuation extends ContinuationImpl {
        public Object state;
        public Object secondaryState;
        public Object altState;
        public Object fallbackState;
        public Object extraState;
        public Object auxState;
        public Object extendedState;
        public Object result;
        public final BazaarPriceService this$0;
        public int count;

        public AsyncContinuation(BazaarPriceService this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return BazaarPriceService.executeAsync(this.this$0, null, this);
        }
    }

    public static final class SecondaryAsyncContinuation extends ContinuationImpl {
        public Object result;
        public final BazaarPriceService this$0;
        public int count;

        public SecondaryAsyncContinuation(BazaarPriceService this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.executeAsyncSecondary(this);
        }
    }

    public static final class AltAsyncContinuation extends ContinuationImpl {
        public Object result;
        public final BazaarPriceService this$0;
        public int count;

        public AltAsyncContinuation(BazaarPriceService this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.executeAsync(this);
        }
    }

    public static final class FallbackAsyncContinuation extends ContinuationImpl {
        public Object state;
        public Object secondaryState;
        public Object altState;
        public Object fallbackState;
        public Object extraState;
        public Object result;
        public final BazaarPriceService this$0;
        public int count;

        public FallbackAsyncContinuation(BazaarPriceService this0, Continuation continuation) {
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

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object state;
        public boolean enabled;
        public int label;
        public Object receiver;

        public AsyncTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope receiver2 = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Deferred deferred;
            Object item;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    deferred = CoroutineUtils.async(receiver2, new SecondaryAsyncTask(null));
                    this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                    this.state = deferred;
                    this.label = 1;
                    item = BazaarPriceService.INSTANCE.executeAsyncSecondary(this);
                    if (item == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    deferred = (Deferred) this.state;
                    ResultKt.throwOnFailure(obj);
                    item = obj;
                    break;
                case 2:
                    boolean enabled2 = this.enabled;
                    ResultKt.throwOnFailure(obj);
                    return Boolean.valueOf((Boolean) obj && enabled2);
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            boolean flag = (Boolean) item;
            this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
            this.state = SpillingKt.nullOutSpilledVariable(deferred);
            this.enabled = flag;
            this.label = 2;
            item = deferred.await(this);
            return item == coroutineSuspended ? coroutineSuspended : Boolean.valueOf((Boolean) item && flag);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            AsyncTask asyncTask = new AsyncTask(continuation);
            asyncTask.receiver = obj;
            return asyncTask;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public int label;

            public SecondaryAsyncTask(Continuation continuation) {
                super(2, continuation);
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        this.label = 1;
                        Object item = BazaarPriceService.INSTANCE.executeAsync(this);
                        return item == coroutineSuspended ? coroutineSuspended : item;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        return obj;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                return new SecondaryAsyncTask(continuation);
            }

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }
        }
    }
}
