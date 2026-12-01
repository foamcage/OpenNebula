package zip.nebula.client.network.http;

import androidx.compose.runtime.internal.StabilityInferred;
import io.ktor.client.HttpClient;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.UtilsKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMessageBuilder;
import io.ktor.http.HttpMethod;
import io.ktor.http.HttpStatusCodeKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonArray;
import kotlinx.serialization.json.JsonDecoder;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonEncoder;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonObjectBuilder;
import kotlinx.serialization.json.JsonPrimitive;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SkyBlockItemApiClient {

    public static final SkyBlockItemApiClient INSTANCE = new SkyBlockItemApiClient();

    public static volatile Map entries = MapsKt.emptyMap();

    public static volatile Map secondaryEntries = MapsKt.emptyMap();

    public static volatile boolean active;

    public static long timestamp;

    public static final Object syncLock = new Object();

    public final boolean isActive() {
        return active;
    }

    public final SkyBlockItemApiClient.ApiItem resolveEntries(String str) {
        return (SkyBlockItemApiClient.ApiItem) entries.get(str);
    }

    public final SkyBlockItemApiClient.ApiItem resolveSecondaryEntries(String str) {
        return (SkyBlockItemApiClient.ApiItem) secondaryEntries.get(str.toLowerCase(Locale.ROOT));
    }

    // $VF: Extended synchronized range to monitorexit
    public final void updateActive() {
        if (!active) {
            synchronized (this) {
                if (!active) {
                    KotlinReflectBridge.BuildersKt_runBlockingK$default(null, new SkyBlockItemApiClient.AsyncTask(null), 1, null);
                }
            }
        }
    }

    // $VF: Could not create synchronized statement, marking monitor enters and exits
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public final void updateActiveSecondary() {
        if (!active) {
            long nowMs = System.currentTimeMillis();
            Object obj = syncLock;
            // $VF: monitorenter
            synchronized (obj) {
            }
            label38: {
                try {
                    if (nowMs - timestamp >= 60000L) {
                        timestamp = nowMs;
                        break label38;
                    }
                } finally {
                    // $VF: monitorexit
                }
                return;
            }
            CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new SkyBlockItemApiClient.SecondaryAsyncTask(null));
        }
    }

    // $VF: Handled exception range with multiple entry points by splitting it
    // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
    private Object fetchAsync(Continuation continuation) {
        SkyBlockItemApiClient.AsyncContinuation asyncContinuation;
        label161: {
            if (continuation instanceof SkyBlockItemApiClient.AsyncContinuation) {
                asyncContinuation = (SkyBlockItemApiClient.AsyncContinuation) continuation;
                if ((asyncContinuation.count & -2147483648) != 0) {
                    asyncContinuation.count -= Integer.MIN_VALUE;
                    break label161;
                }
            }
            asyncContinuation = new SkyBlockItemApiClient.AsyncContinuation(this, continuation);
        }
        Object obj;
        label155: {
            Object ex;
            label154: {
                label165: {
                    Object result = asyncContinuation.result;
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch(asyncContinuation.count) {
                        case 0:
                            ResultKt.throwOnFailure(result);
                            SkyBlockItemApiClient skyBlockItemApiClient = this;
                            try {
                                obj = skyBlockItemApiClient;
                                HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
                                String str = "https://api.nebulaclient.net/hypixel/items";
                                HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
                                HttpRequestKt.url(httpRequestBuilder, str);
                                HttpMessageBuilder httpMessageBuilder = httpRequestBuilder;
                                String sessionStatus = NebulaClient.INSTANCE.getSessionStatus();
                                if (sessionStatus == null) {
                                    sessionStatus = "";
                                }
                                UtilsKt.bearerAuth(httpMessageBuilder, sessionStatus);
                                httpRequestBuilder.setMethod(HttpMethod.Get);
                                HttpStatement httpStatement = new HttpStatement(httpRequestBuilder, http_client);
                                asyncContinuation.state = SpillingKt.nullOutSpilledVariable(obj);
                                asyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(http_client);
                                asyncContinuation.altState = SpillingKt.nullOutSpilledVariable(str);
                                asyncContinuation.fallbackState = SpillingKt.nullOutSpilledVariable(asyncContinuation);
                                asyncContinuation.extraState = SpillingKt.nullOutSpilledVariable(http_client);
                                asyncContinuation.auxState = SpillingKt.nullOutSpilledVariable(http_client);
                                asyncContinuation.extendedState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                                asyncContinuation.deferredState = SpillingKt.nullOutSpilledVariable(http_client);
                                asyncContinuation.pendingState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                                asyncContinuation.count = 1;
                                ex = httpStatement.execute(asyncContinuation);
                            } catch (Throwable throwable) {
                                ex = throwable;
                                break label154;
                            }
                            if (ex == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            boolean flag = false;
                            boolean matched = false;
                            boolean matched2 = false;
                            boolean matched3 = false;
                            boolean matched4 = false;
                            HttpRequestBuilder pendingState = (HttpRequestBuilder) asyncContinuation.pendingState;
                            HttpClient deferredState = (HttpClient) asyncContinuation.deferredState;
                            HttpRequestBuilder extendedState = (HttpRequestBuilder) asyncContinuation.extendedState;
                            HttpClient auxState = (HttpClient) asyncContinuation.auxState;
                            HttpClient extraState = (HttpClient) asyncContinuation.extraState;
                            SkyBlockItemApiClient.AsyncContinuation fallbackState = (SkyBlockItemApiClient.AsyncContinuation) asyncContinuation.fallbackState;
                            String altState = (String) asyncContinuation.altState;
                            HttpClient secondaryState = (HttpClient) asyncContinuation.secondaryState;
                            obj = (SkyBlockItemApiClient) asyncContinuation.state;
                            try {
                                ResultKt.throwOnFailure(result);
                                ex = result;
                                break;
                            } catch (Throwable throwable2) {
                                ex = throwable2;
                                break label154;
                            }
                        case 2:
                            boolean matched5 = false;
                            HttpResponse secondaryState2 = (HttpResponse) asyncContinuation.secondaryState;
                            obj = (SkyBlockItemApiClient) asyncContinuation.state;
                            try {
                                ResultKt.throwOnFailure(result);
                                ex = result;
                                break label165;
                            } catch (Throwable throwable3) {
                                ex = throwable3;
                                break label154;
                            }
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    try {
                        Object httpResponse = (ex);
                        if (!HttpStatusCodeKt.isSuccess(((HttpResponse) httpResponse).getStatus())) {
                            String text = "HTTP " + ((HttpResponse) httpResponse).getStatus().getValue();
                            throw new IllegalStateException(text.toString());
                        }
                        asyncContinuation.state = SpillingKt.nullOutSpilledVariable(obj);
                        asyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(httpResponse);
                        asyncContinuation.altState = null;
                        asyncContinuation.fallbackState = null;
                        asyncContinuation.extraState = null;
                        asyncContinuation.auxState = null;
                        asyncContinuation.extendedState = null;
                        asyncContinuation.deferredState = null;
                        asyncContinuation.pendingState = null;
                        asyncContinuation.count = 2;
                        ex = KotlinReflectBridge.HttpResponseKt_bodyAsText$default(((HttpResponse) httpResponse), null, asyncContinuation, 1, null);
                    } catch (Throwable throwable4) {
                        ex = throwable4;
                        break label154;
                    }
                    if (ex == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                try {
                    obj = KotlinResultUtils.of((java.lang.String)(ex));
                    break label155;
                } catch (Throwable throwable5) {
                    ex = throwable5;
                }
            }
            Throwable ex2 = ((Throwable) ex);
            obj = KotlinResultUtils.of(ResultKt.createFailure(ex2));
        }
        Throwable ex3 = KotlinResultUtils.exceptionOrNull(obj);
        if (ex3 != null) {
            obj = ex3;
            NebulaClient.INSTANCE.getLOGGER().warn("Failed to load the SkyBlock item list: " + ((Throwable) obj).getMessage());
            return Unit.INSTANCE;
        } else {
            String text2 = (String) obj;
            Object item4;
            try {
                item4 = this;
                JsonElement jsonElem = (JsonElement) KotlinStdlib.jsonObjectGet(JsonElementKt.getJsonObject(NebulaRuntime.getJSON().parseToJsonElement(text2)), "items");
                item4 = KotlinResultUtils.of(jsonElem != null ? JsonElementKt.getJsonArray(jsonElem) : null);
            } catch (Throwable throwable6) {
                item4 = KotlinResultUtils.of(ResultKt.createFailure(throwable6));
            }
            obj = (JsonArray) (KotlinResultUtils.isFailure(item4) ? null : item4);
            if (obj == null) {
                return Unit.INSTANCE;
            } else {
                item4 = (Iterable) obj;
                Collection list = new ArrayList();
                for (Object item : ((Iterable)(item4))) {
                    JsonElement jsonElem2 = (JsonElement) item;
                    Object item5;
                    try {
                        Json json = NebulaRuntime.getJSON();
                        json.getSerializersModule();
                        item5 = KotlinResultUtils.of((SkyBlockItemApiClient.ApiItem) json.decodeFromJsonElement(SkyBlockItemApiClient.ApiItem.COMPANION.createSerializer(), jsonElem2));
                    } catch (Throwable throwable7) {
                        item5 = KotlinResultUtils.of(ResultKt.createFailure(throwable7));
                    }
                    SkyBlockItemApiClient.ApiItem apiItem = (SkyBlockItemApiClient.ApiItem) (KotlinResultUtils.isFailure(item5) ? null : item5);
                    if (apiItem != null) {
                        SkyBlockItemApiClient.ApiItem apiItem2 = apiItem;
                        list.add(apiItem2);
                    }
                }
                List list2 = (List) list;
                obj = list2;
                int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault((Iterable) obj, 10)), 16);
                Map map = new LinkedHashMap(idx);
                for (Object item2 : ((Iterable)(obj))) {
                    SkyBlockItemApiClient.ApiItem apiItem3 = (SkyBlockItemApiClient.ApiItem) item2;
                    map.put(apiItem3.getId(), item2);
                }
                entries = map;
                obj = list2;
                int index = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault((Iterable) obj, 10)), 16);
                map = new LinkedHashMap(index);
                for (Object item3 : ((Iterable)(obj))) {
                    SkyBlockItemApiClient.ApiItem apiItem4 = (SkyBlockItemApiClient.ApiItem) item3;
                    map.put(apiItem4.getName().toLowerCase(Locale.ROOT), item3);
                }
                secondaryEntries = map;
                active = true;
                return Unit.INSTANCE;
            }
        }
    }

    public static final Object executeAsync(SkyBlockItemApiClient skyBlockItemApiClient, Continuation continuation) {
        return skyBlockItemApiClient.fetchAsync(continuation);
    }

    public static final class AsyncContinuation extends ContinuationImpl {

        public Object state;

        public Object secondaryState;

        public Object altState;

        public Object fallbackState;

        public Object extraState;

        public Object auxState;

        public Object extendedState;

        public Object deferredState;

        public Object pendingState;

        public Object result;

        public final SkyBlockItemApiClient this$0;

        public int count;

        public AsyncContinuation(SkyBlockItemApiClient this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return SkyBlockItemApiClient.executeAsync(this.this$0, this);
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public AsyncTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    SkyBlockItemApiClient skyBlockItemApiClient = SkyBlockItemApiClient.INSTANCE;
                    Continuation continuation = this;
                    this.label = 1;
                    if (SkyBlockItemApiClient.executeAsync(skyBlockItemApiClient, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new SkyBlockItemApiClient.AsyncTask(continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SkyBlockItemApiClient.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public SecondaryAsyncTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    SkyBlockItemApiClient.INSTANCE.updateActive();
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new SkyBlockItemApiClient.SecondaryAsyncTask(continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SkyBlockItemApiClient.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    @Serializable(with = SkyBlockItemApiClient.ApiItem.Companion.class)
    public static final class ApiItem {

        public static final SkyBlockItemApiClient.ApiItem.Companion COMPANION = new SkyBlockItemApiClient.ApiItem.Companion(null);

        public final String id;

        public final String name;

        public final double npcSellPrice;

        public final Map extraData;


        public static final SerialDescriptor DESCRIPTOR = KotlinReflectBridge.SerialDescriptorsKt_buildClassSerialDescriptor$default("ApiItem", new SerialDescriptor[0], null, 4, null);

        public ApiItem(String id2, String name2, double npcSellPrice2, Map extraData2) {
            this.id = id2;
            this.name = name2;
            this.npcSellPrice = npcSellPrice2;
            this.extraData = extraData2;
        }

        public final String getId() {
            return this.id;
        }

        public final String getName() {
            return this.name;
        }

        public final double getNpcSellPrice() {
            return this.npcSellPrice;
        }

        public final Map getExtraData() {
            return this.extraData;
        }

        @Override
        public String toString() {
            Map extraData2 = this.extraData;
            double npcSellPrice2 = this.npcSellPrice;
            String name2 = this.name;
            String id2 = this.id;
            return "ApiItem(id=" + id2 + ", name=" + name2 + ", npcSellPrice=" + npcSellPrice2 + ", extraData=" + extraData2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.id.hashCode();
            idx = idx * 31 + this.name.hashCode();
            idx = idx * 31 + Double.hashCode(this.npcSellPrice);
            return idx * 31 + this.extraData.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof SkyBlockItemApiClient.ApiItem)) {
                return false;
            } else {
                SkyBlockItemApiClient.ApiItem apiItem = (SkyBlockItemApiClient.ApiItem) other;
                if (!Objects.equals(this.id, apiItem.id)) {
                    return false;
                } else if (!Objects.equals(this.name, apiItem.name)) {
                    return false;
                } else {
                    return !(Double.compare(this.npcSellPrice, apiItem.npcSellPrice) != 0) && (Objects.equals(this.extraData, apiItem.extraData));
                }
            }
        }

        public static final SerialDescriptor getDESCRIPTOR() {
            return DESCRIPTOR;
        }

        public static final class Companion implements KSerializer<Object> {

            public Companion() {
            }

            @Override
            public SerialDescriptor getDescriptor() {
                return SkyBlockItemApiClient.ApiItem.getDESCRIPTOR();
            }

            public SkyBlockItemApiClient.ApiItem resolveEntry(Decoder decoder) {
                double value = 0.0;
                if (!(decoder instanceof JsonDecoder)) {
                    throw new SerializationException("This class can only be used with JSON");
                } else {
                    JsonDecoder jsonDecoder = (decoder instanceof JsonDecoder ? (JsonDecoder) decoder : null);
                    JsonObject jsonObject = JsonElementKt.getJsonObject(jsonDecoder.decodeJsonElement());
                    JsonElement jsonElem = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObject, "id");
                    if (jsonElem != null) {
                        JsonPrimitive jsonPrimitive = JsonElementKt.getJsonPrimitive(jsonElem);
                        if (jsonPrimitive != null) {
                            String content = jsonPrimitive.getContent();
                            if (content != null) {
                                String str = content;
                                JsonElement jsonElem2 = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObject, "name");
                                if (jsonElem2 != null) {
                                    JsonPrimitive jsonPrimitive2 = JsonElementKt.getJsonPrimitive(jsonElem2);
                                    if (jsonPrimitive2 != null) {
                                        String content2 = jsonPrimitive2.getContent();
                                        if (content2 != null) {
                                            String text;
                                            label43: {
                                                text = content2;
                                                JsonElement jsonElem3 = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObject, "npc_sell_price");
                                                if (jsonElem3 != null) {
                                                    JsonPrimitive jsonPrimitive3 = JsonElementKt.getJsonPrimitive(jsonElem3);
                                                    if (jsonPrimitive3 != null) {
                                                        Double doubleOrNull = JsonElementKt.getDoubleOrNull(jsonPrimitive3);
                                                        if (doubleOrNull != null) {
                                                            value = doubleOrNull;
                                                            break label43;
                                                        }
                                                    }
                                                }
                                                value = 0.0;
                                            }
                                            double value2 = value;
                                            Map map = MapsKt.toMutableMap(jsonObject);
                                            map.remove("id");
                                            map.remove("name");
                                            map.remove("npc_sell_price");
                                            return new SkyBlockItemApiClient.ApiItem(str, text, value2, map);
                                        }
                                    }
                                }
                                throw new SerializationException("Missing 'name'");
                            }
                        }
                    }
                    throw new SerializationException("Missing 'id'");
                }
            }

            public void updateEncoder(Encoder encoder, SkyBlockItemApiClient.ApiItem apiItem) {
                if (!(encoder instanceof JsonEncoder)) {
                    throw new SerializationException("This class can only be used with JSON");
                } else {
                    JsonEncoder jsonEncoder = (encoder instanceof JsonEncoder ? (JsonEncoder) encoder : null);
                    JsonObjectBuilder jsonObjectBuilder = new JsonObjectBuilder();
                    JsonObjectBuilder jsonObjectBuilder2 = jsonObjectBuilder;
                    jsonObjectBuilder.put("id", JsonElementKt.JsonPrimitive(apiItem.getId()));
                    jsonObjectBuilder.put("name", JsonElementKt.JsonPrimitive(apiItem.getName()));
                    jsonObjectBuilder.put("npc_sell_price", JsonElementKt.JsonPrimitive(apiItem.getNpcSellPrice()));
                    Map extraData2 = apiItem.getExtraData();
                    for (Entry entry : ((Iterable<java.util.Map.Entry>)(extraData2.entrySet()))) {
                        String key = (String) entry.getKey();
                        JsonElement value = (JsonElement) entry.getValue();
                        jsonObjectBuilder2.put(key, value);
                    }
                    JsonObject jsonObj = jsonObjectBuilder.build();
                    jsonEncoder.encodeJsonElement(jsonObj);
                }
            }

            public final KSerializer createSerializer() {
                return SkyBlockItemApiClient.ApiItem.COMPANION;
            }

            @Override
            public Object deserialize(Decoder decoder) {
                return this.resolveEntry(decoder);
            }

            @Override
            public void serialize(Encoder encoder, Object obj) {
                this.updateEncoder(encoder, (SkyBlockItemApiClient.ApiItem) obj);
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }
        }
    }
}
