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
import zip.nebula.client.assets.AssetRepository;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class HypixelApiClient {
   public static final HypixelApiClient INSTANCE = new HypixelApiClient();

   public final Object executeAsync(String str, Continuation continuation) {
      HypixelApiClient.AsyncContinuation asyncContinuation;
      label34: {
         if (continuation instanceof HypixelApiClient.AsyncContinuation) {
            asyncContinuation = (HypixelApiClient.AsyncContinuation)continuation;
            if ((asyncContinuation.count & -2147483648) != 0) {
               asyncContinuation.count -= Integer.MIN_VALUE;
               break label34;
            }
         }

         asyncContinuation = new HypixelApiClient.AsyncContinuation(this, continuation);
      }

      Object result = asyncContinuation.result;
      Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
      String text2;
      Object obj;
      switch (asyncContinuation.count) {
         case 0:
            ResultKt.throwOnFailure(result);
            text2 = StringsKt.removePrefix(StringsKt.removePrefix(str, "https://api.hypixel.net/"), "/");
            HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
            String text3 = "https://api.nebulaclient.net/hypixel/" + text2;
            boolean flag = false;
            boolean matched = false;
            HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
            boolean matched2 = false;
            HttpRequestKt.url(httpRequestBuilder, text3);
            boolean matched3 = false;
            boolean matched4 = false;
            httpRequestBuilder.setMethod(HttpMethod.Get);
            boolean matched5 = false;
            obj = new HttpStatement(httpRequestBuilder, http_client);
            asyncContinuation.state = SpillingKt.nullOutSpilledVariable(str);
            asyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(text2);
            asyncContinuation.altState = SpillingKt.nullOutSpilledVariable(http_client);
            asyncContinuation.fallbackState = SpillingKt.nullOutSpilledVariable(text3);
            asyncContinuation.extraState = SpillingKt.nullOutSpilledVariable(http_client);
            asyncContinuation.auxState = SpillingKt.nullOutSpilledVariable(http_client);
            asyncContinuation.extendedState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
            asyncContinuation.deferredState = SpillingKt.nullOutSpilledVariable(http_client);
            asyncContinuation.pendingState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
            asyncContinuation.count = 1;
            obj = ((HttpStatement)obj).execute(asyncContinuation);
            if (obj == coroutineSuspended) {
               return coroutineSuspended;
            }
            break;
         case 1:
            boolean matched6 = false;
            boolean matched7 = false;
            boolean matched8 = false;
            boolean matched9 = false;
            HttpRequestBuilder pendingState = (HttpRequestBuilder)asyncContinuation.pendingState;
            HttpClient deferredState = (HttpClient)asyncContinuation.deferredState;
            HttpRequestBuilder extendedState = (HttpRequestBuilder)asyncContinuation.extendedState;
            HttpClient auxState = (HttpClient)asyncContinuation.auxState;
            HttpClient extraState = (HttpClient)asyncContinuation.extraState;
            String fallbackState = (String)asyncContinuation.fallbackState;
            HttpClient altState = (HttpClient)asyncContinuation.altState;
            text2 = (String)asyncContinuation.secondaryState;
            str = (String)asyncContinuation.state;
            ResultKt.throwOnFailure(result);
            obj = result;
            break;
         case 2:
            text2 = (String)asyncContinuation.secondaryState;
            str = (String)asyncContinuation.state;
            ResultKt.throwOnFailure(result);
            return result;
         default:
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
      }

      HttpResponse httpResponse = (HttpResponse)obj;
      asyncContinuation.state = SpillingKt.nullOutSpilledVariable(str);
      asyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(text2);
      asyncContinuation.altState = null;
      asyncContinuation.fallbackState = null;
      asyncContinuation.extraState = null;
      asyncContinuation.auxState = null;
      asyncContinuation.extendedState = null;
      asyncContinuation.deferredState = null;
      asyncContinuation.pendingState = null;
      asyncContinuation.count = 2;
      obj = (HttpStatement)KotlinReflectBridge.HttpResponseKt_bodyAsText$default(httpResponse, null, asyncContinuation, 1, null);
      return obj == coroutineSuspended ? coroutineSuspended : obj;
   }

   public final String resolveText(String str) {
      return (String)KotlinReflectBridge.BuildersKt_runBlockingK$default(null, new HypixelApiClient.AsyncTask(str, null), 1, null);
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

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.count |= Integer.MIN_VALUE;
         return this.this$0.executeAsync(null, this);
      }

      public AsyncContinuation(HypixelApiClient this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final String text;

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Object item;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               item = HypixelApiClient.INSTANCE;
               String text2 = this.text;
               Continuation continuation = this;
               this.label = 1;
               item = (HypixelApiClient)((HypixelApiClient)(item)).executeAsync(text2, continuation);
               if (item == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               item = (HypixelApiClient)obj;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return item;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((HypixelApiClient.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public AsyncTask(String text2, Continuation continuation) {
         super(2, continuation);
         this.text = text2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new HypixelApiClient.AsyncTask(this.text, continuation);
      }
   }
}
