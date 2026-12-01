package zip.nebula.client.network.http;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.ktor.client.HttpClient;
import io.ktor.client.call.HttpClientCall;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import io.ktor.http.HttpStatusCode;
import io.ktor.util.reflect.TypeInfo;
import java.time.Duration;
import java.util.Locale;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.sync.Mutex;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class MojangProfileLookup {
   public static final MojangProfileLookup INSTANCE = new MojangProfileLookup();
   public static final com.github.benmanes.caffeine.cache.Cache lookupCache = Caffeine.newBuilder()
      .maximumSize(256L)
      .expireAfterWrite(Duration.ofHours(6L))
      .build();
   public static final Mutex lock = KotlinReflectBridge.MutexKt_Mutex$default(false, 1, null);

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public final Object resolveText(String str, Continuation continuation) {
      MojangProfileLookup.Profile profile = null;
      MojangProfileLookup.FetchProfileContinuation fetchProfileContinuation;
      label529: {
         if (continuation instanceof MojangProfileLookup.FetchProfileContinuation) {
            fetchProfileContinuation = (MojangProfileLookup.FetchProfileContinuation)continuation;
            if ((fetchProfileContinuation.counter & -2147483648) != 0) {
               fetchProfileContinuation.counter -= Integer.MIN_VALUE;
               break label529;
            }
         }

         fetchProfileContinuation = new MojangProfileLookup.FetchProfileContinuation(this, continuation);
      }

      Mutex mutex;
      Object obj;
      Object ex;
      label532: {
         label543: {
            String text;
            label534: {
               Object item;
               label535: {
                  Object result = fetchProfileContinuation.result;
                  item = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                  switch (fetchProfileContinuation.counter) {
                     case 0:
                        ResultKt.throwOnFailure(result);
                        mutex = lock;
                        obj = null;
                        boolean flag = false;
                        fetchProfileContinuation.value = str;
                        fetchProfileContinuation.activeValue = mutex;
                        fetchProfileContinuation.counter = 1;
                        if (mutex.lock(obj, fetchProfileContinuation) == item) {
                           return item;
                        }
                        break;
                     case 1:
                        boolean matched = false;
                        obj = null;
                        mutex = (Mutex)fetchProfileContinuation.activeValue;
                        str = (String)fetchProfileContinuation.value;
                        ResultKt.throwOnFailure(result);
                        break;
                     case 2:
                        boolean matched2 = false;
                        boolean matched3 = false;
                        text = (String)fetchProfileContinuation.currentValue;
                        obj = null;
                        mutex = (Mutex)fetchProfileContinuation.activeValue;
                        str = (String)fetchProfileContinuation.value;

                        try {
                           ResultKt.throwOnFailure(result);
                           ex = result;
                           break label535;
                        } catch (Throwable throwable) {
                           ex = throwable;
                           break label532;
                        }
                     case 3:
                        boolean matched4 = false;
                        boolean matched5 = false;
                        boolean matched6 = false;
                        MojangProfileLookup.FetchProfileContinuation cachedValue = (MojangProfileLookup.FetchProfileContinuation)fetchProfileContinuation.cachedValue;
                        HttpResponse secondaryValue = (HttpResponse)fetchProfileContinuation.secondaryValue;
                        HttpResponse primaryValue = (HttpResponse)fetchProfileContinuation.primaryValue;
                        text = (String)fetchProfileContinuation.currentValue;
                        obj = null;
                        mutex = (Mutex)fetchProfileContinuation.activeValue;
                        str = (String)fetchProfileContinuation.value;

                        try {
                           ResultKt.throwOnFailure(result);
                           ex = result;
                           break label534;
                        } catch (Throwable throwable2) {
                           ex = throwable2;
                           break label532;
                        }
                     default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                  }

                  try {
                     CharSequence text2 = str;
                     if (!new Regex("[A-Za-z0-9_]{1,16}").matches(text2)) {
                        String text3 = "Enter a valid Minecraft username.";
                        throw new IllegalArgumentException(text3.toString());
                     }

                     text = str.toLowerCase(Locale.ROOT);
                     MojangProfileLookup.Profile ifPresent = (MojangProfileLookup.Profile)lookupCache.getIfPresent(text);
                     if (ifPresent != null) {
                        MojangProfileLookup.Profile profile2 = ifPresent;
                        profile = profile2;
                        break label543;
                     }

                     long val = DurationKt.toDuration(10, DurationUnit.SECONDS);
                     Function2 profileLookupCoroutine = new MojangProfileLookup.ProfileLookupCoroutine(str, null);
                     fetchProfileContinuation.value = str;
                     fetchProfileContinuation.activeValue = mutex;
                     fetchProfileContinuation.currentValue = text;
                     fetchProfileContinuation.counter = 2;
                     ex = KotlinReflectBridge.TimeoutKt_withTimeout_KLykuaI(val, profileLookupCoroutine, fetchProfileContinuation);
                  } catch (Throwable throwable3) {
                     ex = throwable3;
                     break label532;
                  }

                  if (ex == item) {
                     return item;
                  }
               }

               try {
                  Object httpResponse = (ex);
                  if (!Objects.equals(((HttpResponse) httpResponse).getStatus(), HttpStatusCode.Companion.getOK())) {

                     String text4 = switch (((HttpResponse) httpResponse).getStatus().getValue()) {
                        case 204, 404 -> "Minecraft player '" + str + "' was not found.";
                        case 429 -> "Mojang is rate limiting profile lookups. Try again later.";
                        default -> "Mojang profile lookup failed. Try again later.";
                     };
                     throw new IllegalArgumentException(text4.toString());
                  }

                  HttpClientCall call = ((HttpResponse) httpResponse).getCall();
                  KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(String.class);
                  KClass kClass = orCreateKotlinClass;

                  KType kType;
                  try {
                     kType = Reflection.typeOf(String.class);
                  } catch (Throwable throwable4) {
                     kType = null;
                  }

                  TypeInfo typeInfo = new TypeInfo(kClass, false, kType);
                  fetchProfileContinuation.value = SpillingKt.nullOutSpilledVariable(str);
                  fetchProfileContinuation.activeValue = mutex;
                  fetchProfileContinuation.currentValue = text;
                  fetchProfileContinuation.primaryValue = SpillingKt.nullOutSpilledVariable(httpResponse);
                  fetchProfileContinuation.secondaryValue = SpillingKt.nullOutSpilledVariable(httpResponse);
                  fetchProfileContinuation.cachedValue = SpillingKt.nullOutSpilledVariable(fetchProfileContinuation);
                  fetchProfileContinuation.counter = 3;
                  ex = call.bodyNullable(typeInfo, fetchProfileContinuation);
               } catch (Throwable throwable5) {
                  ex = throwable5;
                  break label532;
               }

               if (ex == item) {
                  return item;
               }
            }

            try {
               if (ex == null) {
                  throw new NullPointerException("null cannot be cast to non-null type kotlin.String");
               }

               Object text5 = (ex);
               Json json = NebulaRuntime.getJSON();
               json.getSerializersModule();
               MojangProfileLookup.Response response = (MojangProfileLookup.Response)json.decodeFromString(MojangProfileLookup.Response.COMPANION.getSerializer(), ((String) text5));
               CharSequence id = response.getId();
               if (!new Regex("[0-9a-fA-F]{32}").matches(id)) {
                  String text6 = "Mojang returned an invalid profile.";
                  throw new IllegalArgumentException(text6.toString());
               }

               CharSequence id2 = response.getId();
               Regex regex = new Regex("(.{8})(.{4})(.{4})(.{4})(.{12})");
               String text7 = "$1-$2-$3-$4-$5";
               java.util.UUID uuid = java.util.UUID.fromString(regex.replace(id2, text7));
               MojangProfileLookup.Profile profile3 = new MojangProfileLookup.Profile(uuid, response.getName());
               lookupCache.put(text, profile3);
               profile = profile3;
            } catch (Throwable throwable6) {
               ex = throwable6;
               break label532;
            }
         }

         MojangProfileLookup.Profile profile4;
         try {
            profile4 = profile;
         } catch (Throwable throwable7) {
            ex = throwable7;
            break label532;
         }

         mutex.unlock(obj);
         return profile4;
      }

      Throwable ex2 = ((Throwable) ex);
      mutex.unlock(obj);
      throw KotlinResultUtils.sneakyThrow(ex2);
   }

   public static final class Profile {
      public final java.util.UUID uuid;
      public final String name;

      public Profile(java.util.UUID uuid2, String name2) {
         this.uuid = uuid2;
         this.name = name2;
      }

      public final java.util.UUID getUuid() {
         return this.uuid;
      }

      public final String getName() {
         return this.name;
      }

      @Override
      public String toString() {
         return "Profile(uuid=" + this.uuid + ", name=" + this.name + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.uuid.hashCode();
         return idx * 31 + this.name.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MojangProfileLookup.Profile)) {
            return false;
         } else {
            MojangProfileLookup.Profile profile = (MojangProfileLookup.Profile)other;
            return (Objects.equals(this.uuid, profile.uuid)) && (Objects.equals(this.name, profile.name));
         }
      }
   }

   @Serializable
   public static final class Response {
      public static final MojangProfileLookup.Response.Companion COMPANION = new MojangProfileLookup.Response.Companion(null);
      public final String id;
      public final String name;

      public final String getId() {
         return this.id;
      }

      public final String getName() {
         return this.name;
      }

      @Override
      public String toString() {
         return "Response(id=" + this.id + ", name=" + this.name + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.id.hashCode();
         return idx * 31 + this.name.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MojangProfileLookup.Response)) {
            return false;
         } else {
            MojangProfileLookup.Response response = (MojangProfileLookup.Response)other;
            return (Objects.equals(this.id, response.id)) && (Objects.equals(this.name, response.name));
         }
      }

      @JvmStatic
      public static final void writeSelf(MojangProfileLookup.Response response, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         compositeEncoder.encodeStringElement(serialDescriptor, 0, response.id);
         compositeEncoder.encodeStringElement(serialDescriptor, 1, response.name);
      }

      public Response(int idx, String id2, String name2, SerializationConstructorMarker serializationMarker) {
         if (3 != (3 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 3, MojangProfileLookup.Response.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.id = id2;
         this.name = name2;
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final MojangProfileLookup.Response.Serializer INSTANCE = new MojangProfileLookup.Response.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, MojangProfileLookup.Response response) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            MojangProfileLookup.Response.writeSelf(response, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final MojangProfileLookup.Response deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            String str = null;
            String text = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            if (compositeDecoder.decodeSequentially()) {
               str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
               idx |= 1;
               text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
               idx |= 2;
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
                        text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                        idx |= 2;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new MojangProfileLookup.Response(idx, str, text, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (MojangProfileLookup.Response)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.duels.MinecraftProfiles.Response", INSTANCE, 2);
            pluginGeneratedSerialDescriptor.addElement("id", false);
            pluginGeneratedSerialDescriptor.addElement("name", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer getSerializer() {
            return MojangProfileLookup.Response.Serializer.INSTANCE;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public static final class ProfileLookupCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object value;
      public Object activeValue;
      public Object currentValue;
      public Object primaryValue;
      public Object secondaryValue;
      public Object cachedValue;
      public Object nextValue;
      public int label;
      public final String activeLabel;

      public ProfileLookupCoroutine(String activeLabel2, Continuation continuation) {
         super(2, continuation);
         this.activeLabel = activeLabel2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Object item;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
               String str = "https://api.mojang.com/users/profiles/minecraft/" + this.activeLabel;
               boolean flag = false;
               boolean matched = false;
               HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
               boolean matched2 = false;
               HttpRequestKt.url(httpRequestBuilder, str);
               boolean matched3 = false;
               boolean matched4 = false;
               httpRequestBuilder.setMethod(HttpMethod.Get);
               boolean matched5 = false;
               item = new HttpStatement(httpRequestBuilder, http_client);
               Continuation continuation = this;
               this.value = SpillingKt.nullOutSpilledVariable(http_client);
               this.activeValue = SpillingKt.nullOutSpilledVariable(str);
               this.currentValue = SpillingKt.nullOutSpilledVariable(http_client);
               this.primaryValue = SpillingKt.nullOutSpilledVariable(http_client);
               this.secondaryValue = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
               this.cachedValue = SpillingKt.nullOutSpilledVariable(http_client);
               this.nextValue = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
               this.label = 1;
               item = ((HttpStatement)item).execute(continuation);
               if (item == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               boolean matched6 = false;
               boolean matched7 = false;
               boolean matched8 = false;
               boolean matched9 = false;
               HttpRequestBuilder nextValue2 = (HttpRequestBuilder)this.nextValue;
               HttpClient cachedValue2 = (HttpClient)this.cachedValue;
               HttpRequestBuilder secondaryValue2 = (HttpRequestBuilder)this.secondaryValue;
               HttpClient primaryValue2 = (HttpClient)this.primaryValue;
               HttpClient currentValue2 = (HttpClient)this.currentValue;
               String activeValue2 = (String)this.activeValue;
               HttpClient value2 = (HttpClient)this.value;
               ResultKt.throwOnFailure(obj);
               item = obj;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return item;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new MojangProfileLookup.ProfileLookupCoroutine(this.activeLabel, continuation);
      }

      public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
         return ((MojangProfileLookup.ProfileLookupCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.resolveCoroutineScope((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class FetchProfileContinuation extends ContinuationImpl {
      public Object value;
      public Object activeValue;
      public Object currentValue;
      public Object primaryValue;
      public Object secondaryValue;
      public Object cachedValue;
      public Object result;
      public final MojangProfileLookup this$0;
      public int counter;

      public FetchProfileContinuation(MojangProfileLookup this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.counter |= Integer.MIN_VALUE;
         return this.this$0.resolveText(null, this);
      }
   }
}
