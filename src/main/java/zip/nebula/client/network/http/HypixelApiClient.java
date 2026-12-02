package zip.nebula.client.network.http;

import io.ktor.client.HttpClient;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class HypixelApiClient {
    public static final HypixelApiClient INSTANCE = new HypixelApiClient();

    public final Object executeAsync(String str, Continuation continuation) {
        AsyncContinuation cont = unwrapContinuation(continuation);
        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        String relativePath;
        Object responseObj;

        switch (cont.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                relativePath = StringsKt.removePrefix(StringsKt.removePrefix(str, "https://api.hypixel.net/"), "/");
                HttpClient httpClient = NebulaRuntime.getHTTP_CLIENT();
                String targetUrl = "https://api.nebulaclient.net/hypixel/" + relativePath;
                HttpRequestBuilder requestBuilder = buildGetRequest(targetUrl);
                HttpStatement statement = new HttpStatement(requestBuilder, httpClient);
                cont.state = SpillingKt.nullOutSpilledVariable(str);
                cont.secondaryState = SpillingKt.nullOutSpilledVariable(relativePath);
                cont.altState = SpillingKt.nullOutSpilledVariable(httpClient);
                cont.fallbackState = SpillingKt.nullOutSpilledVariable(targetUrl);
                cont.extraState = SpillingKt.nullOutSpilledVariable(httpClient);
                cont.auxState = SpillingKt.nullOutSpilledVariable(httpClient);
                cont.extendedState = SpillingKt.nullOutSpilledVariable(requestBuilder);
                cont.deferredState = SpillingKt.nullOutSpilledVariable(httpClient);
                cont.pendingState = SpillingKt.nullOutSpilledVariable(requestBuilder);
                cont.count = 1;
                responseObj = statement.execute(cont);
                if (responseObj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                relativePath = (String) cont.secondaryState;
                str = (String) cont.state;
                ResultKt.throwOnFailure(result);
                responseObj = result;
                break;
            case 2:
                ResultKt.throwOnFailure(result);
                return result;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }

        HttpResponse httpResponse = (HttpResponse) responseObj;
        clearSpilledSlots(cont, str, relativePath);
        cont.count = 2;
        Object body = KotlinReflectBridge.HttpResponseKt_bodyAsText$default(httpResponse, null, cont, 1, null);
        return body == coroutineSuspended ? coroutineSuspended : body;
    }

    private static HttpRequestBuilder buildGetRequest(String url) {
        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
        HttpRequestKt.url(requestBuilder, url);
        requestBuilder.setMethod(HttpMethod.Get);
        return requestBuilder;
    }

    private static void clearSpilledSlots(AsyncContinuation cont, String rawUrl, String relativePath) {
        cont.state = SpillingKt.nullOutSpilledVariable(rawUrl);
        cont.secondaryState = SpillingKt.nullOutSpilledVariable(relativePath);
        cont.altState = null;
        cont.fallbackState = null;
        cont.extraState = null;
        cont.auxState = null;
        cont.extendedState = null;
        cont.deferredState = null;
        cont.pendingState = null;
    }

    private AsyncContinuation unwrapContinuation(Continuation continuation) {
        if (continuation instanceof AsyncContinuation existing && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            return existing;
        }
        return new AsyncContinuation(this, continuation);
    }

    public final String resolveText(String str) {
        return (String) KotlinReflectBridge.BuildersKt_runBlockingK$default(null, new AsyncTask(str, null), 1, null);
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
        public final HypixelApiClient this$0;
        public int count;

        public AsyncContinuation(HypixelApiClient this0, Continuation continuation) {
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
        public int label;
        public final String text;

        public AsyncTask(String text2, Continuation continuation) {
            super(2, continuation);
            this.text = text2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    Object item = HypixelApiClient.INSTANCE.executeAsync(this.text, this);
                    return item == coroutineSuspended ? coroutineSuspended : item;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    return obj;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(this.text, continuation);
        }
    }
}
