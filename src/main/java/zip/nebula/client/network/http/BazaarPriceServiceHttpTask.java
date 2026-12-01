package zip.nebula.client.network.http;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.ktor.client.HttpClient;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.UtilsKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.ContentType.Application;
import io.ktor.http.HttpMessageBuilder;
import io.ktor.http.HttpMessagePropertiesKt;
import io.ktor.http.HttpMethod;
import io.ktor.http.HttpStatusCodeKt;
import io.ktor.http.content.NullBody;
import io.ktor.http.content.OutgoingContent;
import io.ktor.util.reflect.TypeInfo;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Reflection;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Deferred;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.HypixelItemNbtParser;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class BazaarPriceServiceHttpTask extends SuspendLambda implements Function1<Object, Object> {
      public Object state;
      public Object secondaryState;
      public Object altState;
      public Object fallbackState;
      public Object extraState;
      public Object auxState;
      public Object extendedState;
      public Object deferredState;
      public Object pendingState;
      public int label;

      public BazaarPriceServiceHttpTask(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Json json;
         Object httpStatement;
         label32: {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            BazaarPriceService bazaarPriceService;
            String str;
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  bazaarPriceService = BazaarPriceService.INSTANCE;
                  str = "https://api.nebulaclient.net/hypixel/prices/bazaar";
                  boolean flag = false;
                  HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
                  boolean matched = false;
                  boolean matched2 = false;
                  Object httpRequestBuilder = new HttpRequestBuilder();
                  boolean matched3 = false;
                  HttpRequestKt.url(((HttpRequestBuilder) httpRequestBuilder), str);
                  boolean matched4 = false;
                  httpStatement = ((httpRequestBuilder));
                  String sessionStatus = NebulaClient.INSTANCE.getSessionStatus();
                  if (sessionStatus == null) {
                     sessionStatus = "";
                  }

                  UtilsKt.bearerAuth((io.ktor.http.HttpMessageBuilder)(httpStatement), sessionStatus);
                  boolean matched5 = false;
                  ((HttpRequestBuilder) httpRequestBuilder).setMethod(HttpMethod.Get);
                  boolean matched6 = false;
                  httpStatement = new HttpStatement(((HttpRequestBuilder) httpRequestBuilder), http_client);
                  Continuation continuation = this;
                  this.state = SpillingKt.nullOutSpilledVariable(bazaarPriceService);
                  this.secondaryState = SpillingKt.nullOutSpilledVariable(str);
                  this.altState = SpillingKt.nullOutSpilledVariable(http_client);
                  this.fallbackState = SpillingKt.nullOutSpilledVariable(str);
                  this.extraState = SpillingKt.nullOutSpilledVariable(http_client);
                  this.auxState = SpillingKt.nullOutSpilledVariable(http_client);
                  this.extendedState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                  this.deferredState = SpillingKt.nullOutSpilledVariable(http_client);
                  this.pendingState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                  this.label = 1;
                  httpStatement = ((((HttpStatement) httpStatement).execute(continuation)));
                  if (httpStatement == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  break;
               case 1:
                  boolean matched7 = false;
                  boolean matched8 = false;
                  boolean matched9 = false;
                  boolean matched10 = false;
                  boolean matched11 = false;
                  HttpRequestBuilder pendingState2 = (HttpRequestBuilder)this.pendingState;
                  HttpClient deferredState2 = (HttpClient)this.deferredState;
                  HttpRequestBuilder extendedState2 = (HttpRequestBuilder)this.extendedState;
                  HttpClient auxState2 = (HttpClient)this.auxState;
                  HttpClient extraState2 = (HttpClient)this.extraState;
                  String fallbackState2 = (String)this.fallbackState;
                  HttpClient altState2 = (HttpClient)this.altState;
                  str = (String)this.secondaryState;
                  bazaarPriceService = (BazaarPriceService)this.state;
                  ResultKt.throwOnFailure(obj);
                  httpStatement = ((obj));
                  break;
               case 2:
                  boolean matched12 = false;
                  HttpResponse fallbackState3 = (HttpResponse)this.fallbackState;
                  json = (Json)this.altState;
                  str = (String)this.secondaryState;
                  bazaarPriceService = (BazaarPriceService)this.state;
                  ResultKt.throwOnFailure(obj);
                  httpStatement = obj;
                  break label32;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            Object httpResponse = (httpStatement);
            if (!HttpStatusCodeKt.isSuccess(((HttpResponse) httpResponse).getStatus())) {
               String text = "HTTP " + ((HttpResponse) httpResponse).getStatus().getValue();
               throw new IllegalStateException(text.toString());
            }

            json = NebulaRuntime.getJSON();
            Continuation continuation2 = this;
            this.state = SpillingKt.nullOutSpilledVariable(bazaarPriceService);
            this.secondaryState = SpillingKt.nullOutSpilledVariable(str);
            this.altState = json;
            this.fallbackState = SpillingKt.nullOutSpilledVariable(httpResponse);
            this.extraState = null;
            this.auxState = null;
            this.extendedState = null;
            this.deferredState = null;
            this.pendingState = null;
            this.label = 2;
            httpStatement = KotlinReflectBridge.HttpResponseKt_bodyAsText$default(((HttpResponse) httpResponse), null, continuation2, 1, null);
            if (httpStatement == coroutineSuspended) {
               return coroutineSuspended;
            }
         }

         Object text2 = (httpStatement);
         json.getSerializersModule();
         return ((BazaarPriceService.AltEntry)json.decodeFromString(BazaarPriceService.AltEntry.COMPANION.createSerializer(), ((String) text2))).getProducts();
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new BazaarPriceServiceHttpTask(continuation);
      }

      public final Object invokeCoroutine(Continuation continuation) {
         return ((BazaarPriceServiceHttpTask)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj) {
         return this.invokeCoroutine((Continuation)obj);
      }
   }
