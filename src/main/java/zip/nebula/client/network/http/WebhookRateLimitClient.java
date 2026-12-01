package zip.nebula.client.network.http;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import io.ktor.client.plugins.HttpTimeoutConfig;
import io.ktor.client.statement.HttpResponse;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.channels.Channel;
import kotlinx.coroutines.channels.ChannelIterator;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.EventBinding;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.CoroutineUtils;
public final class WebhookRateLimitClient {
   public static final WebhookRateLimitClient INSTANCE = new WebhookRateLimitClient();
   public static final ConcurrentHashMap concurrentMap = new ConcurrentHashMap();
   public static final ConcurrentHashMap primaryConcurrentMap = new ConcurrentHashMap();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf84b30} ({@code Java_zip_nebula_client_IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll}
    * @jniSymbol {@code llllllIlIIIlIlIIIIIIllIllIllIlllIlIllIlIIlIlIlIllllIIlllIlllllll}
    */
   public final native void enqueueWebhookPayload(EventBinding eventBinding, Map map, boolean flag);

   public static void invokeWithDefaults(WebhookRateLimitClient webhookRateLimitClient, EventBinding eventBinding, Map map, boolean flag, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      webhookRateLimitClient.enqueueWebhookPayload(eventBinding, map, flag);
   }

   private void startChannel(Channel channel) {
      CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new WebhookRateLimitClient.AsyncTask(channel, null));
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf84b30} ({@code Java_zip_nebula_client_IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll}
    * @jniSymbol {@code IIIlIllIlIIlllIIIIlIIllIlIllIIlIIlllIIlllIIllIIllIIIIlllIlIIlIIl}
    */
   private final native Object dispatchWebhookEntryAsync(WebhookRateLimitClient.SendTask sendTask, Continuation continuation);

   private Object resolveText(String str, String str2, byte[] byteVals, Continuation continuation) {
      return byteVals != null
         ? this.postWebhookMultipartAsync(str, str2, byteVals, continuation)
         : this.postWebhookJsonAsync(str, str2, continuation);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf84b30} ({@code Java_zip_nebula_client_IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll}
    * @jniSymbol {@code IllIIIlIIIIlIlIIIlllIIIlIlIIIlIlIlIIIIIlIIIlIIIlIllIIIIlllIIlIIl}
    */
   private final native Object postWebhookJsonAsync(String str, String str2, Continuation continuation);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf84b30} ({@code Java_zip_nebula_client_IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll}
    * @jniSymbol {@code IIIIlIlIlIIIIIIIIllIlllIIIllIIIIllIllIIIllIllIIllIlIlllIIlIIIIll}
    */
   private final native Object postWebhookMultipartAsync(String str, String str2, byte[] byteVals, Continuation continuation);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf84b30} ({@code Java_zip_nebula_client_IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll}
    * @jniSymbol {@code IIlIIIlIIIIIIlIlIIIIIIllllllllIIIlllIIlIlllIIIIllIIlllIlIlIllIII}
    */
   private final native Object drainWebhookQueueAsync(Continuation continuation);

   private long getRetryAfter(HttpResponse httpResponse) {
      String str = httpResponse.getHeaders().get("Retry-After");
      Double value = str != null ? StringsKt.toDoubleOrNull(str) : null;
      long val = value != null ? (long)(value * (double)1000) : 1000L;
      return RangesKt.coerceIn(val, 1000L, 30000L);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf84b30} ({@code Java_zip_nebula_client_IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll}
    * @jniSymbol {@code llIlllllllIlIlIIlIIlIlIIIlIIIIIllIlllIlIIlllllllIIIlIlIIlIIlllIl}
    */
   private final native void applyRateLimitBackoff(WebhookRateLimitClient.SendTask sendTask, int idx);

   private static final Unit resolveHttpTimeoutConfig(HttpTimeoutConfig httpTimeoutConfig) {
      httpTimeoutConfig.setRequestTimeoutMillis(10000L);
      httpTimeoutConfig.setConnectTimeoutMillis(10000L);
      httpTimeoutConfig.setSocketTimeoutMillis(10000L);
      return Unit.INSTANCE;
   }

   private static final Unit resolveHttpTimeoutConfigPrimary(HttpTimeoutConfig httpTimeoutConfig) {
      httpTimeoutConfig.setRequestTimeoutMillis(20000L);
      httpTimeoutConfig.setConnectTimeoutMillis(10000L);
      httpTimeoutConfig.setSocketTimeoutMillis(20000L);
      return Unit.INSTANCE;
   }

   public static final Object resolveWebhookRateLimitClient(WebhookRateLimitClient webhookRateLimitClient, WebhookRateLimitClient.SendTask sendTask, Continuation continuation) {
      return webhookRateLimitClient.dispatchWebhookEntryAsync(sendTask, continuation);
   }

   public static final Object resolveWebhookRateLimitClient(WebhookRateLimitClient webhookRateLimitClient, Continuation continuation) {
      return webhookRateLimitClient.drainWebhookQueueAsync(continuation);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf84b30}
    * JNI Export: {@code Java_zip_nebula_client_IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIIIlIlIIIIlIllllIlIIIlIllIllIlIllIlIllllIlIlIlllIlIIIIllllIllll}
    */
   private static native void $obliqa();

   public static final class SendTask {
      public final EventBinding binding;
      public final Map context;
      public final boolean isTest;

      public SendTask(EventBinding binding2, Map context2, boolean isTest2) {
         this.binding = binding2;
         this.context = context2;
         this.isTest = isTest2;
      }

      public final EventBinding getBinding() {
         return this.binding;
      }

      public final Map getContext() {
         return this.context;
      }

      public final boolean isTest() {
         return this.isTest;
      }

      @Override
      public String toString() {
         boolean isTest2 = this.isTest;
         Map context2 = this.context;
         EventBinding binding2 = this.binding;
         return "SendTask(binding=" + binding2 + ", context=" + context2 + ", isTest=" + isTest2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.binding.hashCode();
         idx = idx * 31 + this.context.hashCode();
         return idx * 31 + Boolean.hashCode(this.isTest);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WebhookRateLimitClient.SendTask)) {
            return false;
         } else {
            WebhookRateLimitClient.SendTask sendTask = (WebhookRateLimitClient.SendTask)other;
            if (!Objects.equals(this.binding, sendTask.binding)) {
               return false;
            } else {
               return (Objects.equals(this.context, sendTask.context)) && (this.isTest == sendTask.isTest);
            }
         }
      }
   }

   public static final class SuspendContinuation extends ContinuationImpl {
      public Object payload;
      public Object result;
      public final WebhookRateLimitClient this$0;
      public int count;

      public SuspendContinuation(WebhookRateLimitClient this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.count |= Integer.MIN_VALUE;
         return WebhookRateLimitClient.resolveWebhookRateLimitClient(this.this$0, this);
      }
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object payload;
      public Object primaryPayload;
      public Object secondaryPayload;
      public int count;
      public Object receiver;
      public final Channel channel;

      public AsyncTask(Channel channel2, Continuation continuation) {
         super(2, continuation);
         this.channel = channel2;
      }

      @Override
      public final Object invokeSuspend(Object param1) {
         CoroutineScope scope = (CoroutineScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         ChannelIterator iter;
         boolean hasNextResult = false;
         boolean resumingFromHasNext = false;

         switch (this.count) {
            case 0:
               ResultKt.throwOnFailure(param1);
               iter = this.channel.iterator();
               break;
            case 1:
               iter = (ChannelIterator)this.payload;
               ResultKt.throwOnFailure(param1);
               hasNextResult = (Boolean)param1;
               resumingFromHasNext = true;
               break;
            case 2:
               iter = (ChannelIterator)this.payload;
               try {
                  ResultKt.throwOnFailure(param1);
               } catch (Throwable t) {
                  NebulaClient.INSTANCE.getLOGGER().warn("Webhook send failed", t);
               }
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         while (true) {
            if (!resumingFromHasNext) {
               this.receiver = scope;
               this.payload = iter;
               this.primaryPayload = null;
               this.secondaryPayload = null;
               this.count = 1;
               Object res = iter.hasNext(this);
               if (res == coroutineSuspended) {
                  return coroutineSuspended;
               }
               hasNextResult = (Boolean)res;
            }
            resumingFromHasNext = false;
            if (!hasNextResult) {
               return Unit.INSTANCE;
            }

            WebhookRateLimitClient.SendTask task = (WebhookRateLimitClient.SendTask)iter.next();
            try {
               this.receiver = scope;
               this.payload = iter;
               this.primaryPayload = null;
               this.secondaryPayload = null;
               this.count = 2;
               if (WebhookRateLimitClient.resolveWebhookRateLimitClient(WebhookRateLimitClient.INSTANCE, task, this) == coroutineSuspended) {
                  return coroutineSuspended;
               }
            } catch (Throwable t) {
               NebulaClient.INSTANCE.getLOGGER().warn("Webhook send failed", t);
            }
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         WebhookRateLimitClient.AsyncTask asyncTask = new WebhookRateLimitClient.AsyncTask(this.channel, continuation);
         asyncTask.receiver = obj;
         return asyncTask;
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((WebhookRateLimitClient.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class PrimarySuspendContinuation extends ContinuationImpl {
      public Object payload;
      public Object primaryPayload;
      public Object secondaryPayload;
      public Object alternatePayload;
      public Object fallbackPayload;
      public int count;
      public long timestamp;
      public Object result;
      public final WebhookRateLimitClient this$0;
      public int primaryCount;

      public PrimarySuspendContinuation(WebhookRateLimitClient this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.primaryCount |= Integer.MIN_VALUE;
         return WebhookRateLimitClient.resolveWebhookRateLimitClient(this.this$0, null, this);
      }
   }
}
