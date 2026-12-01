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
public final class BazaarPriceService {
   public static final BazaarPriceService INSTANCE;
   public static final StateSnapshot entry;
   public static final StateSnapshot secondaryEntry;
   public static final com.github.benmanes.caffeine.cache.Cache cache;

   public final boolean isEntry() {
      return entry.getState() != null && secondaryEntry.getState() != null;
   }

   public final BazaarPriceService.Helper resolveEntry(String str) {
      Map state = (Map)entry.getState();
      return state != null ? (BazaarPriceService.Helper)state.get(str) : null;
   }

   public final Long resolveSecondaryEntry(String str) {
      Map state = (Map)secondaryEntry.getState();
      if (state != null) {
         Long val = (Long)state.get(str);
         if (val != null) {
            Long val2 = val;
            long val3 = val2.longValue();
            return val3 > 0L ? val2 : null;
         }
      }

      return null;
   }

   public final Double resolveAmount(String str) {
      SkyBlockItemApiClient.INSTANCE.updateActiveSecondary();
      SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveEntries(str);
      Double value;
      if (apiItem != null) {
         Double npcSellPrice = apiItem.getNpcSellPrice();
         double value2 = npcSellPrice.doubleValue();
         value = value2 > 0.0 ? npcSellPrice : null;
      } else {
         value = null;
      }

      return value;
   }

   public final void updateEntry() {
      entry.getState();
      secondaryEntry.getState();
   }

   public final Object executeAsync(Continuation continuation) {
      BazaarPriceService.AltAsyncContinuation altAsyncContinuation;
      label32: {
         if (continuation instanceof BazaarPriceService.AltAsyncContinuation) {
            altAsyncContinuation = (BazaarPriceService.AltAsyncContinuation)continuation;
            if ((altAsyncContinuation.count & -2147483648) != 0) {
               altAsyncContinuation.count -= Integer.MIN_VALUE;
               break label32;
            }
         }

         altAsyncContinuation = new BazaarPriceService.AltAsyncContinuation(this, continuation);
      }

      Object result = altAsyncContinuation.result;
      Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
      Object obj;
      switch (altAsyncContinuation.count) {
         case 0:
            ResultKt.throwOnFailure(result);
            obj = entry;
            altAsyncContinuation.count = 1;
            obj = (StateSnapshot)((StateSnapshot)(obj)).executeAsync(altAsyncContinuation);
            if (obj == coroutineSuspended) {
               return coroutineSuspended;
            }
            break;
         case 1:
            ResultKt.throwOnFailure(result);
            obj = (StateSnapshot)result;
            break;
         default:
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
      }

      return Boolean.valueOf(obj != null);
   }

   public final Object executeAsyncSecondary(Continuation continuation) {
      BazaarPriceService.SecondaryAsyncContinuation secondaryAsyncContinuation;
      label32: {
         if (continuation instanceof BazaarPriceService.SecondaryAsyncContinuation) {
            secondaryAsyncContinuation = (BazaarPriceService.SecondaryAsyncContinuation)continuation;
            if ((secondaryAsyncContinuation.count & -2147483648) != 0) {
               secondaryAsyncContinuation.count -= Integer.MIN_VALUE;
               break label32;
            }
         }

         secondaryAsyncContinuation = new BazaarPriceService.SecondaryAsyncContinuation(this, continuation);
      }

      Object result = secondaryAsyncContinuation.result;
      Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
      Object obj;
      switch (secondaryAsyncContinuation.count) {
         case 0:
            ResultKt.throwOnFailure(result);
            obj = secondaryEntry;
            secondaryAsyncContinuation.count = 1;
            obj = (StateSnapshot)((StateSnapshot)(obj)).executeAsync(secondaryAsyncContinuation);
            if (obj == coroutineSuspended) {
               return coroutineSuspended;
            }
            break;
         case 1:
            ResultKt.throwOnFailure(result);
            obj = (StateSnapshot)result;
            break;
         default:
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
      }

      return Boolean.valueOf(obj != null);
   }

   public final Object executeAsyncAlt(Continuation continuation) {
      return CoroutineScopeKt.coroutineScope(new BazaarPriceService.AsyncTask(null), continuation);
   }

   // $VF: Irreducible bytecode was duplicated to produce valid code
   public final Object executeAsync(List list, Continuation continuation) {
      BazaarPriceService.FallbackAsyncContinuation fallbackAsyncContinuation;
      label127: {
         if (continuation instanceof BazaarPriceService.FallbackAsyncContinuation) {
            fallbackAsyncContinuation = (BazaarPriceService.FallbackAsyncContinuation)continuation;
            if ((fallbackAsyncContinuation.count & -2147483648) != 0) {
               fallbackAsyncContinuation.count -= Integer.MIN_VALUE;
               break label127;
            }
         }

         fallbackAsyncContinuation = new BazaarPriceService.FallbackAsyncContinuation(this, continuation);
      }

      Object result = fallbackAsyncContinuation.result;
      Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
      List list2;
      List list3;
      Iterator it;
      Iterator it2;
      switch (fallbackAsyncContinuation.count) {
         case 0:
            ResultKt.throwOnFailure(result);
            Iterable iterable = list;
            boolean flag = false;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            boolean matched = false;

            for (Object item : iterable) {
               ItemStack stack = (ItemStack)item;
               CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
               String str;
               if (compoundTag != null) {
                  CompoundTag compoundTag2 = compoundTag;
                  str = HypixelItemNbtParser.resolveCount(compoundTag2.copy(), stack.getCount(), stack.getHoverName().getString());
               } else {
                  str = null;
               }

               list4.add(str);
            }

            list2 = (List)list4;
            Iterable iterable2 = CollectionsKt.distinct(CollectionsKt.filterNotNull(list2));
            boolean matched2 = false;
            Collection list5 = new ArrayList();
            boolean matched3 = false;

            for (Object item2 : iterable2) {
               String text2 = (String)item2;
               if (cache.getIfPresent(text2) == null) {
                  list5.add(item2);
               }
            }

            list3 = (List)list5;
            it = CollectionsKt.chunked(list3, 100).iterator();
            if (!it.hasNext()) {
               Iterable iterable3 = list2;
               matched2 = false;
               Collection list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));
               matched3 = false;

               for (Object item3 : iterable3) {
                  String text3 = (String)item3;
                  BazaarPriceService.SecondaryStateSnapshot secondaryStateSnapshot;
                  if (text3 != null) {
                     BazaarPriceService.Entry ifPresent = (BazaarPriceService.Entry)cache.getIfPresent(text3);
                     secondaryStateSnapshot = ifPresent != null ? ifPresent.getEntry() : null;
                  } else {
                     secondaryStateSnapshot = null;
                  }

                  list6.add(secondaryStateSnapshot);
               }

               return (List)list6;
            }

            List list7 = (List)it.next();
            fallbackAsyncContinuation.state = SpillingKt.nullOutSpilledVariable(list);
            fallbackAsyncContinuation.secondaryState = list2;
            fallbackAsyncContinuation.altState = SpillingKt.nullOutSpilledVariable(list3);
            fallbackAsyncContinuation.fallbackState = it;
            fallbackAsyncContinuation.extraState = list7;
            fallbackAsyncContinuation.count = 1;
            Object obj = this.executeAsyncSecondary(list7, fallbackAsyncContinuation);
            if (obj == coroutineSuspended) {
               return coroutineSuspended;
            }

            List list8 = (List)obj;
            Iterable iterable4 = CollectionsKt.zip(list7, list8);
            matched3 = false;
            it2 = iterable4.iterator();
            break;
         case 1:
            List extraState = (List)fallbackAsyncContinuation.extraState;
            it = (Iterator)fallbackAsyncContinuation.fallbackState;
            list3 = (List)fallbackAsyncContinuation.altState;
            list2 = (List)fallbackAsyncContinuation.secondaryState;
            list = (List)fallbackAsyncContinuation.state;
            ResultKt.throwOnFailure(result);
            List list9 = (List)result;
            Iterable iterable5 = CollectionsKt.zip(extraState, list9);
            boolean matched4 = false;
            it2 = iterable5.iterator();
            break;
         default:
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
      }

      while (true) {
         while (!it2.hasNext()) {
            if (!it.hasNext()) {
               Iterable iterable6 = list2;
               Collection list10 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable6, 10));

               for (Object item4 : iterable6) {
                  String text4 = (String)item4;
                  BazaarPriceService.SecondaryStateSnapshot secondaryStateSnapshot2;
                  if (text4 != null) {
                     BazaarPriceService.Entry ifPresent2 = (BazaarPriceService.Entry)cache.getIfPresent(text4);
                     secondaryStateSnapshot2 = ifPresent2 != null ? ifPresent2.getEntry() : null;
                  } else {
                     secondaryStateSnapshot2 = null;
                  }

                  list10.add(secondaryStateSnapshot2);
               }

               return (List)list10;
            }

            List list11 = (List)it.next();
            fallbackAsyncContinuation.state = SpillingKt.nullOutSpilledVariable(list);
            fallbackAsyncContinuation.secondaryState = list2;
            fallbackAsyncContinuation.altState = SpillingKt.nullOutSpilledVariable(list3);
            fallbackAsyncContinuation.fallbackState = it;
            fallbackAsyncContinuation.extraState = list11;
            fallbackAsyncContinuation.count = 1;
            Object item5 = this.executeAsyncSecondary(list11, fallbackAsyncContinuation);
            if (item5 == coroutineSuspended) {
               return coroutineSuspended;
            }

            List list12 = (List)item5;
            Iterable iterable7 = CollectionsKt.zip(list11, list12);
            it2 = iterable7.iterator();
         }

         Object item6 = it2.next();
         Pair pair = (Pair)item6;
         String text5 = (String)pair.component1();
         BazaarPriceService.SecondaryHelper secondaryHelper = (BazaarPriceService.SecondaryHelper)pair.component2();
         BazaarPriceService.SecondaryStateSnapshot secondaryStateSnapshot3;
         if (secondaryHelper != null) {
            secondaryStateSnapshot3 = new BazaarPriceService.SecondaryStateSnapshot(
               secondaryHelper.getItemId(),
               secondaryHelper.getEstimate(),
               secondaryHelper.getPrice(),
               secondaryHelper.getLbin(),
               secondaryHelper.getExactVolume(),
               secondaryHelper.isConfident(),
               secondaryHelper.getLbinAuctionId()
            );
         } else {
            secondaryStateSnapshot3 = null;
         }

         BazaarPriceService.SecondaryStateSnapshot secondaryStateSnapshot4 = secondaryStateSnapshot3;
         cache.put(text5, new BazaarPriceService.Entry(secondaryStateSnapshot4));
      }
   }

   private Object executeAsyncSecondary(List list, Continuation continuation) {
      BazaarPriceService.AsyncContinuation asyncContinuation;
      label85: {
         if (continuation instanceof BazaarPriceService.AsyncContinuation) {
            asyncContinuation = (BazaarPriceService.AsyncContinuation)continuation;
            if ((asyncContinuation.count & -2147483648) != 0) {
               asyncContinuation.count -= Integer.MIN_VALUE;
               break label85;
            }
         }

         asyncContinuation = new BazaarPriceService.AsyncContinuation(this, continuation);
      }

      Json json;
      DeserializationStrategy deserializationStrategy;
      Object httpStatement;
      label89: {
         Object result = asyncContinuation.result;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (asyncContinuation.count) {
            case 0:
               ResultKt.throwOnFailure(result);
               HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
               String str = "https://api.nebulaclient.net/hypixel/prices/items";
               boolean flag = false;
               boolean matched = false;
               Object httpRequestBuilder = new HttpRequestBuilder();
               ((HttpRequestBuilder) httpRequestBuilder).setMethod(HttpMethod.Post);
               boolean matched2 = false;
               HttpRequestKt.url(((HttpRequestBuilder) httpRequestBuilder), str);
               boolean matched3 = false;
               httpStatement = ((httpRequestBuilder));
               String sessionStatus = NebulaClient.INSTANCE.getSessionStatus();
               if (sessionStatus == null) {
                  sessionStatus = "";
               }

               UtilsKt.bearerAuth((io.ktor.http.HttpMessageBuilder)(httpStatement), sessionStatus);
               HttpMessagePropertiesKt.contentType(((HttpRequestBuilder) httpRequestBuilder), Application.INSTANCE.getJson());
               Object text2 = NebulaRuntime.getJSON()
                  .encodeToString((kotlinx.serialization.SerializationStrategy)BuiltinSerializersKt.ListSerializer(BuiltinSerializersKt.serializer(StringCompanionObject.INSTANCE)), list);
               boolean matched4 = false;
               if (text2 == null) {
                  ((HttpRequestBuilder) httpRequestBuilder).setBody(NullBody.INSTANCE);
                  httpStatement = ((Reflection.getOrCreateKotlinClass(String.class)));
                  Object kClass = (httpStatement);

                  KType kType;
                  try {
                     kType = Reflection.typeOf(String.class);
                  } catch (Throwable throwable) {
                     kType = null;
                  }

                  ((HttpRequestBuilder) httpRequestBuilder).setBodyType(new TypeInfo(((KClass) kClass), false, kType));
               } else if (((io.ktor.http.content.OutgoingContent)(text2)) instanceof OutgoingContent) {
                  ((HttpRequestBuilder) httpRequestBuilder).setBody(text2);
                  ((HttpRequestBuilder) httpRequestBuilder).setBodyType(null);
               } else {
                  ((HttpRequestBuilder) httpRequestBuilder).setBody(text2);
                  httpStatement = ((Reflection.getOrCreateKotlinClass(String.class)));
                  Object kClass2 = (httpStatement);

                  KType kType2;
                  try {
                     kType2 = Reflection.typeOf(String.class);
                  } catch (Throwable throwable2) {
                     kType2 = null;
                  }

                  ((HttpRequestBuilder) httpRequestBuilder).setBodyType(new TypeInfo(((KClass) kClass2), false, kType2));
               }

               ((HttpRequestBuilder) httpRequestBuilder).setMethod(HttpMethod.Post);
               boolean matched5 = false;
               httpStatement = new HttpStatement(((HttpRequestBuilder) httpRequestBuilder), http_client);
               asyncContinuation.state = list;
               asyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(http_client);
               asyncContinuation.altState = SpillingKt.nullOutSpilledVariable(str);
               asyncContinuation.fallbackState = SpillingKt.nullOutSpilledVariable(http_client);
               asyncContinuation.extraState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
               asyncContinuation.auxState = SpillingKt.nullOutSpilledVariable(http_client);
               asyncContinuation.extendedState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
               asyncContinuation.count = 1;
               httpStatement = ((((HttpStatement) httpStatement).execute(asyncContinuation)));
               if (httpStatement == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               boolean matched6 = false;
               boolean matched7 = false;
               boolean matched8 = false;
               HttpRequestBuilder extendedState = (HttpRequestBuilder)asyncContinuation.extendedState;
               HttpClient auxState = (HttpClient)asyncContinuation.auxState;
               HttpRequestBuilder extraState = (HttpRequestBuilder)asyncContinuation.extraState;
               HttpClient fallbackState = (HttpClient)asyncContinuation.fallbackState;
               String altState = (String)asyncContinuation.altState;
               HttpClient secondaryState = (HttpClient)asyncContinuation.secondaryState;
               list = (List)asyncContinuation.state;
               ResultKt.throwOnFailure(result);
               httpStatement = ((result));
               break;
            case 2:
               deserializationStrategy = (DeserializationStrategy)asyncContinuation.fallbackState;
               json = (Json)asyncContinuation.altState;
               HttpResponse secondaryState2 = (HttpResponse)asyncContinuation.secondaryState;
               list = (List)asyncContinuation.state;
               ResultKt.throwOnFailure(result);
               httpStatement = result;
               break label89;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         Object httpResponse = (httpStatement);
         if (!HttpStatusCodeKt.isSuccess(((HttpResponse) httpResponse).getStatus())) {
            String text3 = "HTTP " + ((HttpResponse) httpResponse).getStatus().getValue();
            throw new IllegalStateException(text3.toString());
         }

         Json json2 = NebulaRuntime.getJSON();
         deserializationStrategy = BuiltinSerializersKt.ListSerializer(BuiltinSerializersKt.getNullable(BazaarPriceService.SecondaryHelper.COMPANION.createSerializer()));
         json = json2;
         asyncContinuation.state = list;
         asyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(httpResponse);
         asyncContinuation.altState = json;
         asyncContinuation.fallbackState = deserializationStrategy;
         asyncContinuation.extraState = null;
         asyncContinuation.auxState = null;
         asyncContinuation.extendedState = null;
         asyncContinuation.count = 2;
         httpStatement = KotlinReflectBridge.HttpResponseKt_bodyAsText$default(((HttpResponse) httpResponse), null, asyncContinuation, 1, null);
         if (httpStatement == coroutineSuspended) {
            return coroutineSuspended;
         }
      }

      Object obj = httpStatement;
      List list2 = (List)json.decodeFromString(deserializationStrategy, (String)obj);
      if (list2.size() != list.size()) {
         String text4 = list2.size() + " values for " + list.size() + " items";
         throw new IllegalStateException(text4.toString());
      } else {
         return list2;
      }
   }

   public static final Object executeAsync(BazaarPriceService bazaarPriceService, List list, Continuation continuation) {
      return bazaarPriceService.executeAsyncSecondary(list, continuation);
   }

   static {

      INSTANCE = new BazaarPriceService();
      entry = new StateSnapshot("bazaar", new BazaarPriceServiceHttpTask(null));
      secondaryEntry = new StateSnapshot("lowest BIN", new SecondaryHttpTask(null));
      cache = Caffeine.newBuilder().expireAfterWrite(Duration.ofMillis(60000L)).maximumSize(2000L).build();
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
         CoroutineScope receiver2 = (CoroutineScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Deferred deferred;
         Object item;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               deferred = CoroutineUtils.async(receiver2, new BazaarPriceService.AsyncTask.SecondaryAsyncTask(null));
               item = BazaarPriceService.INSTANCE;
               Continuation continuation = this;
               this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
               this.state = deferred;
               this.label = 1;
               item = (BazaarPriceService)((BazaarPriceService)(item)).executeAsyncSecondary(continuation);
               if (item == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               deferred = (Deferred)this.state;
               ResultKt.throwOnFailure(obj);
               item = (BazaarPriceService)obj;
               break;
            case 2:
               boolean enabled2 = this.enabled;
               deferred = (Deferred)this.state;
               ResultKt.throwOnFailure(obj);
               return Boolean.valueOf((Boolean)obj && enabled2);
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         boolean flag = (Boolean)item;
         Continuation continuation2 = this;
         this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
         this.state = SpillingKt.nullOutSpilledVariable(deferred);
         this.enabled = flag;
         this.label = 2;
         item = (BazaarPriceService)deferred.await(continuation2);
         return item == coroutineSuspended ? coroutineSuspended : Boolean.valueOf((Boolean)item && flag);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         BazaarPriceService.AsyncTask asyncTask = new BazaarPriceService.AsyncTask(continuation);
         asyncTask.receiver = obj;
         return asyncTask;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((BazaarPriceService.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;

         public SecondaryAsyncTask(Continuation continuation) {
            super(2, continuation);
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object item;
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  item = BazaarPriceService.INSTANCE;
                  Continuation continuation = this;
                  this.label = 1;
                  item = (BazaarPriceService)((BazaarPriceService)(item)).executeAsync(continuation);
                  if (item == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  break;
               case 1:
                  ResultKt.throwOnFailure(obj);
                  item = (BazaarPriceService)obj;
                  break;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            return item;
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new BazaarPriceService.AsyncTask.SecondaryAsyncTask(continuation);
         }

         public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((BazaarPriceService.AsyncTask.SecondaryAsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
         }
      }
   }


   @Serializable
   public static final class Helper {
      public final double buyPrice;
      public final double sellPrice;

      public final double getBuyPrice() {
         return this.buyPrice;
      }

      public final double getSellPrice() {
         return this.sellPrice;
      }

      @JvmStatic
      public static final void writeSelf(BazaarPriceService.Helper helper, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 0, helper.buyPrice);
         compositeEncoder.encodeDoubleElement(serialDescriptor, 1, helper.sellPrice);
      }

      public Helper(int idx, double buyPrice2, double sellPrice2, SerializationConstructorMarker serializationMarker) {
         if (3 != (3 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 3, BazaarPriceService.Helper.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.buyPrice = buyPrice2;
         this.sellPrice = sellPrice2;
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final BazaarPriceService.Helper.Serializer INSTANCE = new BazaarPriceService.Helper.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, BazaarPriceService.Helper helper) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            BazaarPriceService.Helper.writeSelf(helper, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final BazaarPriceService.Helper deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            double value = 0.0;
            double value2 = 0.0;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            if (compositeDecoder.decodeSequentially()) {
               value = compositeDecoder.decodeDoubleElement(serialDescriptor, 0);
               idx |= 1;
               value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
               idx |= 2;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        value = compositeDecoder.decodeDoubleElement(serialDescriptor, 0);
                        idx |= 1;
                        break;
                     case 1:
                        value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
                        idx |= 2;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new BazaarPriceService.Helper(idx, value, value2, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            return new KSerializer[]{DoubleSerializer.INSTANCE, DoubleSerializer.INSTANCE};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (BazaarPriceService.Helper)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.utils.minecraft.skyblock.prices.ItemPrices.BazaarPrice", INSTANCE, 2
            );
            pluginGeneratedSerialDescriptor.addElement("buyPrice", false);
            pluginGeneratedSerialDescriptor.addElement("sellPrice", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

   }


   public static final class Entry {
      public final BazaarPriceService.SecondaryStateSnapshot entry;

      public Entry(BazaarPriceService.SecondaryStateSnapshot entry2) {
         this.entry = entry2;
      }

      public final BazaarPriceService.SecondaryStateSnapshot getEntry() {
         return this.entry;
      }
   }


   @Serializable
   public static final class SecondaryEntry {
      public static final BazaarPriceService.SecondaryEntry.Companion COMPANION = new BazaarPriceService.SecondaryEntry.Companion(null);
      public final long updatedAt;
      public final Map prices;
      @JvmField
      public static final Lazy[] childSerializers;

      public final Map getPrices() {
         return this.prices;
      }

      @JvmStatic
      public static final void writeSelf(BazaarPriceService.SecondaryEntry secondaryEntry2, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = childSerializers;
         compositeEncoder.encodeLongElement(serialDescriptor, 0, secondaryEntry2.updatedAt);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), secondaryEntry2.prices);
      }

      public SecondaryEntry(int idx, long updatedAt2, Map prices2, SerializationConstructorMarker serializationMarker) {
         if (3 != (3 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 3, BazaarPriceService.SecondaryEntry.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.updatedAt = updatedAt2;
         this.prices = prices2;
      }

      public static final KSerializer createSerializer() {
         return new LinkedHashMapSerializer(StringSerializer.INSTANCE, LongSerializer.INSTANCE);
      }

      public static final Lazy[] getChildSerializers() {
         return childSerializers;
      }

      static {
         Lazy[] lazys = new Lazy[]{null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) BazaarPriceService.SecondaryEntry::createSerializer))};
         childSerializers = lazys;
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final BazaarPriceService.SecondaryEntry.Serializer INSTANCE = new BazaarPriceService.SecondaryEntry.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, BazaarPriceService.SecondaryEntry secondaryEntry2) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            BazaarPriceService.SecondaryEntry.writeSelf(secondaryEntry2, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final BazaarPriceService.SecondaryEntry deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            long val = 0L;
            Map map = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] childSerializers2 = BazaarPriceService.SecondaryEntry.getChildSerializers();
            if (compositeDecoder.decodeSequentially()) {
               val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
               idx |= 1;
               map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), map);
               idx |= 2;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
                        idx |= 1;
                        break;
                     case 1:
                        map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), map);
                        idx |= 2;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new BazaarPriceService.SecondaryEntry(idx, val, map, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] childSerializers2 = BazaarPriceService.SecondaryEntry.getChildSerializers();
            return new KSerializer[]{LongSerializer.INSTANCE, (KSerializer)childSerializers2[1].getValue()};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (BazaarPriceService.SecondaryEntry)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.utils.minecraft.skyblock.prices.ItemPrices.LowestBinResponse", INSTANCE, 2
            );
            pluginGeneratedSerialDescriptor.addElement("updatedAt", false);
            pluginGeneratedSerialDescriptor.addElement("prices", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer createSerializer() {
            return BazaarPriceService.SecondaryEntry.Serializer.INSTANCE;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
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

   @Serializable
   public static final class AltEntry {
      public static final BazaarPriceService.AltEntry.Companion COMPANION = new BazaarPriceService.AltEntry.Companion(null);
      public final long updatedAt;
      public final Map products;
      @JvmField
      public static final Lazy[] childSerializers;

      public final Map getProducts() {
         return this.products;
      }

      @JvmStatic
      public static final void writeSelf(BazaarPriceService.AltEntry altEntry, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = childSerializers;
         compositeEncoder.encodeLongElement(serialDescriptor, 0, altEntry.updatedAt);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), altEntry.products);
      }

      public AltEntry(int idx, long updatedAt2, Map products2, SerializationConstructorMarker serializationMarker) {
         if (3 != (3 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 3, BazaarPriceService.AltEntry.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.updatedAt = updatedAt2;
         this.products = products2;
      }

      public static final KSerializer createSerializer() {
         return new LinkedHashMapSerializer(StringSerializer.INSTANCE, BazaarPriceService.Helper.Serializer.INSTANCE);
      }

      public static final Lazy[] getChildSerializers() {
         return childSerializers;
      }

      static {
         Lazy[] lazys = new Lazy[]{null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) BazaarPriceService.AltEntry::createSerializer))};
         childSerializers = lazys;
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final BazaarPriceService.AltEntry.Serializer INSTANCE = new BazaarPriceService.AltEntry.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, BazaarPriceService.AltEntry altEntry) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            BazaarPriceService.AltEntry.writeSelf(altEntry, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final BazaarPriceService.AltEntry deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            long val = 0L;
            Map map = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] childSerializers2 = BazaarPriceService.AltEntry.getChildSerializers();
            if (compositeDecoder.decodeSequentially()) {
               val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
               idx |= 1;
               map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), map);
               idx |= 2;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
                        idx |= 1;
                        break;
                     case 1:
                        map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), map);
                        idx |= 2;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new BazaarPriceService.AltEntry(idx, val, map, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] childSerializers2 = BazaarPriceService.AltEntry.getChildSerializers();
            return new KSerializer[]{LongSerializer.INSTANCE, (KSerializer)childSerializers2[1].getValue()};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (BazaarPriceService.AltEntry)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.utils.minecraft.skyblock.prices.ItemPrices.BazaarResponse", INSTANCE, 2
            );
            pluginGeneratedSerialDescriptor.addElement("updatedAt", false);
            pluginGeneratedSerialDescriptor.addElement("products", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer createSerializer() {
            return BazaarPriceService.AltEntry.Serializer.INSTANCE;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   @Serializable
   public static final class SecondaryHelper {
      public static final BazaarPriceService.SecondaryHelper.Companion COMPANION = new BazaarPriceService.SecondaryHelper.Companion(null);
      public final String itemId;
      public final String itemName;
      public final String itemUuid;
      public final Long price;
      public final Long estimate;
      public final Long baseEstimate;
      public final Long componentValue;
      public final Long toPurchaseAdd;
      public final Long lbin;
      public final String lbinAuctionId;
      public final Long secondLbin;
      public final Boolean lbinExact;
      public final Double exactVolume;
      public final Double shortExactVolume;
      public final Boolean trendingDown;
      public final Boolean confident;
      public final Long pricingEvaluatedAt;

      public final String getItemId() {
         return this.itemId;
      }

      public final Long getPrice() {
         return this.price;
      }

      public final Long getEstimate() {
         return this.estimate;
      }

      public final Long getLbin() {
         return this.lbin;
      }

      public final String getLbinAuctionId() {
         return this.lbinAuctionId;
      }

      public final Double getExactVolume() {
         return this.exactVolume;
      }

      public final Boolean isConfident() {
         return this.confident;
      }

      @JvmStatic
      public static final void writeSelf(BazaarPriceService.SecondaryHelper secondaryHelper, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         compositeEncoder.encodeStringElement(serialDescriptor, 0, secondaryHelper.itemId);
         compositeEncoder.encodeStringElement(serialDescriptor, 1, secondaryHelper.itemName);
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (secondaryHelper.itemUuid != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, secondaryHelper.itemUuid);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (secondaryHelper.price != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, LongSerializer.INSTANCE, secondaryHelper.price);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (secondaryHelper.estimate != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 4, LongSerializer.INSTANCE, secondaryHelper.estimate);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (secondaryHelper.baseEstimate != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 5, LongSerializer.INSTANCE, secondaryHelper.baseEstimate);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (secondaryHelper.componentValue != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 6, LongSerializer.INSTANCE, secondaryHelper.componentValue);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (secondaryHelper.toPurchaseAdd != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 7, LongSerializer.INSTANCE, secondaryHelper.toPurchaseAdd);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (secondaryHelper.lbin != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 8, LongSerializer.INSTANCE, secondaryHelper.lbin);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (secondaryHelper.lbinAuctionId != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 9, StringSerializer.INSTANCE, secondaryHelper.lbinAuctionId);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 10)) || (secondaryHelper.secondLbin != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 10, LongSerializer.INSTANCE, secondaryHelper.secondLbin);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 11)) || (secondaryHelper.lbinExact != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 11, BooleanSerializer.INSTANCE, secondaryHelper.lbinExact);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 12)) || (secondaryHelper.exactVolume != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 12, DoubleSerializer.INSTANCE, secondaryHelper.exactVolume);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 13)) || (secondaryHelper.shortExactVolume != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 13, DoubleSerializer.INSTANCE, secondaryHelper.shortExactVolume);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 14)) || (secondaryHelper.trendingDown != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 14, BooleanSerializer.INSTANCE, secondaryHelper.trendingDown);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 15)) || (secondaryHelper.confident != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 15, BooleanSerializer.INSTANCE, secondaryHelper.confident);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 16)) || (secondaryHelper.pricingEvaluatedAt != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 16, LongSerializer.INSTANCE, secondaryHelper.pricingEvaluatedAt);
         }
      }

      public SecondaryHelper(
         int idx,
         String itemId2,
         String itemName2,
         String str,
         Long longVal,
         Long longVal2,
         Long longVal3,
         Long longVal4,
         Long longVal5,
         Long longVal6,
         String str2,
         Long longVal7,
         Boolean boolVal,
         Double doubleVal,
         Double doubleVal2,
         Boolean boolVal2,
         Boolean boolVal3,
         Long longVal8,
         SerializationConstructorMarker serializationMarker
      ) {
         if (3 != (3 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 3, BazaarPriceService.SecondaryHelper.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.itemId = itemId2;
         this.itemName = itemName2;
         if ((idx & 4) == 0) {
            this.itemUuid = null;
         } else {
            this.itemUuid = str;
         }

         if ((idx & 8) == 0) {
            this.price = null;
         } else {
            this.price = longVal;
         }

         if ((idx & 16) == 0) {
            this.estimate = null;
         } else {
            this.estimate = longVal2;
         }

         if ((idx & 32) == 0) {
            this.baseEstimate = null;
         } else {
            this.baseEstimate = longVal3;
         }

         if ((idx & 64) == 0) {
            this.componentValue = null;
         } else {
            this.componentValue = longVal4;
         }

         if ((idx & 128) == 0) {
            this.toPurchaseAdd = null;
         } else {
            this.toPurchaseAdd = longVal5;
         }

         if ((idx & 256) == 0) {
            this.lbin = null;
         } else {
            this.lbin = longVal6;
         }

         if ((idx & 512) == 0) {
            this.lbinAuctionId = null;
         } else {
            this.lbinAuctionId = str2;
         }

         if ((idx & 1024) == 0) {
            this.secondLbin = null;
         } else {
            this.secondLbin = longVal7;
         }

         if ((idx & 2048) == 0) {
            this.lbinExact = null;
         } else {
            this.lbinExact = boolVal;
         }

         if ((idx & 4096) == 0) {
            this.exactVolume = null;
         } else {
            this.exactVolume = doubleVal;
         }

         if ((idx & 8192) == 0) {
            this.shortExactVolume = null;
         } else {
            this.shortExactVolume = doubleVal2;
         }

         if ((idx & 16384) == 0) {
            this.trendingDown = null;
         } else {
            this.trendingDown = boolVal2;
         }

         if ((idx & 32768) == 0) {
            this.confident = null;
         } else {
            this.confident = boolVal3;
         }

         if ((idx & 65536) == 0) {
            this.pricingEvaluatedAt = null;
         } else {
            this.pricingEvaluatedAt = longVal8;
         }
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final BazaarPriceService.SecondaryHelper.Serializer INSTANCE = new BazaarPriceService.SecondaryHelper.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, BazaarPriceService.SecondaryHelper secondaryHelper) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            BazaarPriceService.SecondaryHelper.writeSelf(secondaryHelper, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final BazaarPriceService.SecondaryHelper deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            String str = null;
            String text2 = null;
            String text3 = null;
            Long val = null;
            Long val2 = null;
            Long val3 = null;
            Long val4 = null;
            Long val5 = null;
            Long val6 = null;
            String text4 = null;
            Long val7 = null;
            Boolean boolVal = null;
            Double value = null;
            Double value2 = null;
            Boolean boolVal2 = null;
            Boolean boolVal3 = null;
            Long val8 = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            if (compositeDecoder.decodeSequentially()) {
               str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
               idx |= 1;
               text2 = compositeDecoder.decodeStringElement(serialDescriptor, 1);
               idx |= 2;
               text3 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, text3);
               idx |= 4;
               val = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, LongSerializer.INSTANCE, val);
               idx |= 8;
               val2 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, LongSerializer.INSTANCE, val2);
               idx |= 16;
               val3 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, LongSerializer.INSTANCE, val3);
               idx |= 32;
               val4 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 6, LongSerializer.INSTANCE, val4);
               idx |= 64;
               val5 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 7, LongSerializer.INSTANCE, val5);
               idx |= 128;
               val6 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 8, LongSerializer.INSTANCE, val6);
               idx |= 256;
               text4 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 9, StringSerializer.INSTANCE, text4);
               idx |= 512;
               val7 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 10, LongSerializer.INSTANCE, val7);
               idx |= 1024;
               boolVal = (Boolean)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 11, BooleanSerializer.INSTANCE, boolVal);
               idx |= 2048;
               value = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 12, DoubleSerializer.INSTANCE, value);
               idx |= 4096;
               value2 = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 13, DoubleSerializer.INSTANCE, value2);
               idx |= 8192;
               boolVal2 = (Boolean)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 14, BooleanSerializer.INSTANCE, boolVal2);
               idx |= 16384;
               boolVal3 = (Boolean)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 15, BooleanSerializer.INSTANCE, boolVal3);
               idx |= 32768;
               val8 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 16, LongSerializer.INSTANCE, val8);
               idx |= 65536;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                        idx |= 1;
                        break;
                     case 1:
                        text2 = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                        idx |= 2;
                        break;
                     case 2:
                        text3 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, text3);
                        idx |= 4;
                        break;
                     case 3:
                        val = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, LongSerializer.INSTANCE, val);
                        idx |= 8;
                        break;
                     case 4:
                        val2 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, LongSerializer.INSTANCE, val2);
                        idx |= 16;
                        break;
                     case 5:
                        val3 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, LongSerializer.INSTANCE, val3);
                        idx |= 32;
                        break;
                     case 6:
                        val4 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 6, LongSerializer.INSTANCE, val4);
                        idx |= 64;
                        break;
                     case 7:
                        val5 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 7, LongSerializer.INSTANCE, val5);
                        idx |= 128;
                        break;
                     case 8:
                        val6 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 8, LongSerializer.INSTANCE, val6);
                        idx |= 256;
                        break;
                     case 9:
                        text4 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 9, StringSerializer.INSTANCE, text4);
                        idx |= 512;
                        break;
                     case 10:
                        val7 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 10, LongSerializer.INSTANCE, val7);
                        idx |= 1024;
                        break;
                     case 11:
                        boolVal = (Boolean)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 11, BooleanSerializer.INSTANCE, boolVal);
                        idx |= 2048;
                        break;
                     case 12:
                        value = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 12, DoubleSerializer.INSTANCE, value);
                        idx |= 4096;
                        break;
                     case 13:
                        value2 = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 13, DoubleSerializer.INSTANCE, value2);
                        idx |= 8192;
                        break;
                     case 14:
                        boolVal2 = (Boolean)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 14, BooleanSerializer.INSTANCE, boolVal2);
                        idx |= 16384;
                        break;
                     case 15:
                        boolVal3 = (Boolean)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 15, BooleanSerializer.INSTANCE, boolVal3);
                        idx |= 32768;
                        break;
                     case 16:
                        val8 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 16, LongSerializer.INSTANCE, val8);
                        idx |= 65536;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new BazaarPriceService.SecondaryHelper(
               idx, str, text2, text3, val, val2, val3, val4, val5, val6, text4, val7, boolVal, value, value2, boolVal2, boolVal3, val8, null
            );
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            return new KSerializer[]{
               StringSerializer.INSTANCE,
               StringSerializer.INSTANCE,
               BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(BooleanSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(DoubleSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(DoubleSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(BooleanSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(BooleanSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE)
            };
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (BazaarPriceService.SecondaryHelper)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.utils.minecraft.skyblock.prices.ItemPrices.ItemMarketDataResponse", INSTANCE, 17
            );
            pluginGeneratedSerialDescriptor.addElement("itemId", false);
            pluginGeneratedSerialDescriptor.addElement("itemName", false);
            pluginGeneratedSerialDescriptor.addElement("itemUuid", true);
            pluginGeneratedSerialDescriptor.addElement("price", true);
            pluginGeneratedSerialDescriptor.addElement("estimate", true);
            pluginGeneratedSerialDescriptor.addElement("baseEstimate", true);
            pluginGeneratedSerialDescriptor.addElement("componentValue", true);
            pluginGeneratedSerialDescriptor.addElement("toPurchaseAdd", true);
            pluginGeneratedSerialDescriptor.addElement("lbin", true);
            pluginGeneratedSerialDescriptor.addElement("lbinAuctionId", true);
            pluginGeneratedSerialDescriptor.addElement("secondLbin", true);
            pluginGeneratedSerialDescriptor.addElement("lbinExact", true);
            pluginGeneratedSerialDescriptor.addElement("exactVolume", true);
            pluginGeneratedSerialDescriptor.addElement("shortExactVolume", true);
            pluginGeneratedSerialDescriptor.addElement("trendingDown", true);
            pluginGeneratedSerialDescriptor.addElement("confident", true);
            pluginGeneratedSerialDescriptor.addElement("pricingEvaluatedAt", true);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer createSerializer() {
            return BazaarPriceService.SecondaryHelper.Serializer.INSTANCE;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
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

   public static final class SecondaryStateSnapshot {
      public final String text;
      public final Long timestamp;
      public final Long secondaryTimestamp;
      public final Long altTimestamp;
      public final Double amount;
      public final Boolean flag;
      public final String secondaryText;
      @JvmField
      public static final int COMPOSE_STABILITY = 0;

      public SecondaryStateSnapshot(String text2, Long timestamp2, Long secondaryTimestamp2, Long altTimestamp2, Double amount2, Boolean flag2, String secondaryText2) {
         this.text = text2;
         this.timestamp = timestamp2;
         this.secondaryTimestamp = secondaryTimestamp2;
         this.altTimestamp = altTimestamp2;
         this.amount = amount2;
         this.flag = flag2;
         this.secondaryText = secondaryText2;
      }

      public final Long getTimestamp() {
         return this.timestamp;
      }

      public final Long getSecondaryTimestamp() {
         return this.secondaryTimestamp;
      }

      public final Long getAltTimestamp() {
         return this.altTimestamp;
      }

      public final Double getAmount() {
         return this.amount;
      }

      public final Boolean isFlag() {
         return this.flag;
      }

      public final String getSecondaryText() {
         return this.secondaryText;
      }
   }
}
