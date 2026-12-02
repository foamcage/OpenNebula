package zip.nebula.client.skyblock.npc;

import androidx.compose.runtime.internal.StabilityInferred;
import io.ktor.client.HttpClient;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.UtilsKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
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
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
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
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
public final class SkyBlockWikiNpcLookup {
   public static final SkyBlockWikiNpcLookup INSTANCE = new SkyBlockWikiNpcLookup();
   public static final Map entries;
   public static final Regex MATCH_PATTERN = new Regex("^[ \\t]*\\|[ \\t]*location[ \\t]*=[ \\t]*(\\S.*)$", RegexOption.MULTILINE);
   public static final Regex ALT_MATCH_PATTERN = new Regex("\\[\\[([^]|#]+)");
   public static volatile Map secondaryEntries;
   public static final ConcurrentHashMap entriesMap = new ConcurrentHashMap();

   public final Object executeAsync(String str, Continuation continuation) {
      SkyBlockWikiNpcLookup.AltAsyncContinuation altAsyncContinuation;
      label85: {
         if (continuation instanceof SkyBlockWikiNpcLookup.AltAsyncContinuation) {
            altAsyncContinuation = (SkyBlockWikiNpcLookup.AltAsyncContinuation)continuation;
            if ((altAsyncContinuation.count & -2147483648) != 0) {
               altAsyncContinuation.count -= Integer.MIN_VALUE;
               break label85;
            }
         }

         altAsyncContinuation = new SkyBlockWikiNpcLookup.AltAsyncContinuation(this, continuation);
      }

      String text2;
      Map map;
      label79: {
         Object result = altAsyncContinuation.result;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (altAsyncContinuation.count) {
            case 0:
               ResultKt.throwOnFailure(result);
               text2 = this.resolveTextSecondary(str);
               if (text2.length() == 0) {
                  return CollectionsKt.emptyList();
               }

               map = secondaryEntries;
               if (secondaryEntries != null) {
                  break label79;
               }

               altAsyncContinuation.state = SpillingKt.nullOutSpilledVariable(str);
               altAsyncContinuation.secondaryState = text2;
               altAsyncContinuation.count = 1;
               Object asyncResult = this.executeAsync(altAsyncContinuation);
               if (asyncResult == coroutineSuspended) {
                  return coroutineSuspended;
               }
               map = (Map)asyncResult;
               break;
            case 1:
               text2 = (String)altAsyncContinuation.secondaryState;
               str = (String)altAsyncContinuation.state;
               ResultKt.throwOnFailure(result);
               map = (Map)result;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         Object obj = map;
         Map map2 = (Map)obj;
         secondaryEntries = map2;
         map = (Map)obj;
      }

      Map map3 = map;
      SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot = (SkyBlockWikiNpcLookup.StateSnapshot)map3.get(text2);
      if (stateSnapshot != null) {
         SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot2 = stateSnapshot;
         return CollectionsKt.listOf(stateSnapshot2);
      } else {
         LinkedHashMap map4 = new LinkedHashMap();

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map3.entrySet()))) {
            String key = (String)entry.getKey();
            if (key.startsWith(text2)) {
               map4.put(entry.getKey(), entry.getValue());
            }
         }

         Map map5 = map4;
         if (map5.isEmpty()) {
            LinkedHashMap map6 = new LinkedHashMap();

            for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map3.entrySet()))) {
               String key2 = (String)entry2.getKey();
               if (key2.contains(text2)) {
                  map6.put(entry2.getKey(), entry2.getValue());
               }
            }

            map = map6;
         } else {
            map = map5;
         }

         return CollectionsKt.toList(map.values());
      }
   }

   public final Object executeAsyncSecondary(String str, Continuation continuation) {
      return this.executeAsync(str, 8, continuation);
   }

   private Object executeAsync(String str, int idx, Continuation continuation) {
      SkyBlockWikiNpcLookup.FallbackAsyncContinuation fallbackAsyncContinuation;
      label70: {
         if (continuation instanceof SkyBlockWikiNpcLookup.FallbackAsyncContinuation) {
            fallbackAsyncContinuation = (SkyBlockWikiNpcLookup.FallbackAsyncContinuation)continuation;
            if ((fallbackAsyncContinuation.secondaryCount & -2147483648) != 0) {
               fallbackAsyncContinuation.secondaryCount -= Integer.MIN_VALUE;
               break label70;
            }
         }

         fallbackAsyncContinuation = new SkyBlockWikiNpcLookup.FallbackAsyncContinuation(this, continuation);
      }

      Object stage;
      label64: {
         label73: {
            Object result = fallbackAsyncContinuation.result;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (fallbackAsyncContinuation.secondaryCount) {
               case 0:
                  ResultKt.throwOnFailure(result);
                  stage = entries.get(str);
                  if (stage != null) {
                     SkyBlockProfileTracker.Stage stage2 = ((SkyBlockProfileTracker.Stage) stage);
                     return stage2;
                  }

                  if (idx == 0) {
                     return null;
                  }

                  Optional optional = (Optional)entriesMap.get(str);
                  if (optional != null) {
                     Optional optional2 = optional;
                     return OptionalsKt.getOrNull(optional2);
                  }

                  fallbackAsyncContinuation.state = str;
                  fallbackAsyncContinuation.count = idx;
                  fallbackAsyncContinuation.secondaryCount = 1;
                  stage = this.executeAsyncAlt(str, fallbackAsyncContinuation);
                  if (stage == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  break;
               case 1:
                  idx = fallbackAsyncContinuation.count;
                  str = (String)fallbackAsyncContinuation.state;
                  ResultKt.throwOnFailure(result);
                  stage = result;
                  break;
               case 2:
                  boolean flag = false;
                  idx = fallbackAsyncContinuation.count;
                  String altState = (String)fallbackAsyncContinuation.altState;
                  SkyBlockWikiNpcLookup.Helper secondaryState = (SkyBlockWikiNpcLookup.Helper)fallbackAsyncContinuation.secondaryState;
                  str = (String)fallbackAsyncContinuation.state;
                  ResultKt.throwOnFailure(result);
                  stage = result;
                  break label73;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            Object helper = (stage);
            if ((SkyBlockWikiNpcLookup.Helper)(stage) == null) {
               return null;
            }

            SkyBlockWikiNpcLookup.Helper helper2 = ((SkyBlockWikiNpcLookup.Helper) helper);
            stage = entries.get(helper2.getTitle());
            if (stage != null) {
               break label64;
            }

            String text2 = this.extractMatchPattern(helper2.getWikitext());
            if (text2 == null) {
               stage = null;
               break label64;
            }

            String text3 = text2;
            int index = idx - 1;
            fallbackAsyncContinuation.state = str;
            fallbackAsyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(helper2);
            fallbackAsyncContinuation.altState = SpillingKt.nullOutSpilledVariable(text3);
            fallbackAsyncContinuation.count = idx;
            fallbackAsyncContinuation.secondaryCount = 2;
            stage = INSTANCE.executeAsync(text3, index, fallbackAsyncContinuation);
            if (stage == coroutineSuspended) {
               return coroutineSuspended;
            }
         }

         stage = (stage);
      }

      SkyBlockProfileTracker.Stage stage3 = ((SkyBlockProfileTracker.Stage) stage);
      entriesMap.put(str, Optional.ofNullable(stage3));
      return stage3;
   }

   private String extractMatchPattern(String str) {
      MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
      if (match != null) {
         List groups = match.getGroupValues();
         if (groups != null) {
            String text2 = (String)groups.get(1);
            if (text2 != null) {
               String text3 = text2;
               match = KotlinStringUtils.regexFind(ALT_MATCH_PATTERN, text3);
               if (match != null) {
                  List groups2 = match.getGroupValues();
                  if (groups2 != null) {
                     String text4 = (String)groups2.get(1);
                     if (text4 != null) {
                        return StringsKt.trim(text4).toString();
                     }
                  }
               }

               return StringsKt.trim(text3).toString();
            }
         }
      }

      return null;
   }

   private Object executeAsyncAlt(String str, Continuation continuation) {
      SkyBlockWikiNpcLookup.AsyncContinuation asyncContinuation;
      label27: {
         if (continuation instanceof SkyBlockWikiNpcLookup.AsyncContinuation) {
            asyncContinuation = (SkyBlockWikiNpcLookup.AsyncContinuation)continuation;
            if ((asyncContinuation.count & -2147483648) != 0) {
               asyncContinuation.count -= Integer.MIN_VALUE;
               break label27;
            }
         }

         asyncContinuation = new SkyBlockWikiNpcLookup.AsyncContinuation(this, continuation);
      }

      Object result = asyncContinuation.result;
      Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
      Object obj;
      switch (asyncContinuation.count) {
         case 0:
            ResultKt.throwOnFailure(result);
            KSerializer kSerializer = SkyBlockWikiNpcLookup.SecondaryHelper.COMPANION.createSerializer();
            final java.lang.String captured1 = str;
            Function1 callback = httpRequestBuilder -> SkyBlockWikiNpcLookup.parseAction(captured1, (io.ktor.client.request.HttpRequestBuilder) httpRequestBuilder);
            asyncContinuation.state = SpillingKt.nullOutSpilledVariable(str);
            asyncContinuation.count = 1;
            obj = this.executeAsyncAlt(kSerializer, callback, asyncContinuation);
            if (obj == coroutineSuspended) {
               return coroutineSuspended;
            }
            break;
         case 1:
            str = (String)asyncContinuation.state;
            ResultKt.throwOnFailure(result);
            obj = result;
            break;
         default:
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
      }

      return ((SkyBlockWikiNpcLookup.SecondaryHelper)obj).getParse();
   }

   private Object executeAsync(Continuation continuation) {
      SkyBlockWikiNpcLookup.ExtraAsyncContinuation extraAsyncContinuation;
      label88: {
         if (continuation instanceof SkyBlockWikiNpcLookup.ExtraAsyncContinuation) {
            extraAsyncContinuation = (SkyBlockWikiNpcLookup.ExtraAsyncContinuation)continuation;
            if ((extraAsyncContinuation.count & -2147483648) != 0) {
               extraAsyncContinuation.count -= Integer.MIN_VALUE;
               break label88;
            }
         }

         extraAsyncContinuation = new SkyBlockWikiNpcLookup.ExtraAsyncContinuation(this, continuation);
      }

      Object result = extraAsyncContinuation.result;
      Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
      Object obj;
      switch (extraAsyncContinuation.count) {
         case 0:
            ResultKt.throwOnFailure(result);
            KSerializer kSerializer = SkyBlockWikiNpcLookup.EntryAlt.COMPANION.createSerializer();
            Function1 callback = httpRequestBuilder -> SkyBlockWikiNpcLookup.resolveAction((io.ktor.client.request.HttpRequestBuilder) httpRequestBuilder);
            extraAsyncContinuation.count = 1;
            obj = this.executeAsyncAlt(kSerializer, callback, extraAsyncContinuation);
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

      obj = ((SkyBlockWikiNpcLookup.EntryAlt)obj).getBucket();
      if (obj == null) {
         throw new IllegalStateException("it sent no NPC table".toString());
      } else {
         List list = (List)obj;
         Iterable iterable = list;
         Map map = new LinkedHashMap();

         for (Object item : iterable) {
            SkyBlockWikiNpcLookup.SecondaryEntry secondaryEntry = (SkyBlockWikiNpcLookup.SecondaryEntry)item;
            String str = INSTANCE.resolveTextSecondary(secondaryEntry.getName());
            Object item5 = map.get(str);
            if (item5 == null) {
               List list2 = new ArrayList();
               map.put(str, list2);
               obj = list2;
            } else {
               obj = item5;
            }

            List list3 = (List)obj;
            list3.add(item);
         }

         LinkedHashMap map2 = new LinkedHashMap();

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            String key = (String)entry.getKey();
            if (key.length() > 0) {
               map2.put(entry.getKey(), entry.getValue());
            }
         }

         Map map3 = map2;
         map = new LinkedHashMap(MapsKt.mapCapacity(map3.size()));
         Iterable entries2 = map3.entrySet();
         Map map4 = map;

         for (Object item2 : entries2) {
            Entry entry2 = (Entry)item2;
            Object key2 = entry2.getKey();
            Entry entry3 = (Entry)item2;
            Object item6 = key2;
            List value = (List)entry3.getValue();
            obj = INSTANCE.resolveText(((SkyBlockWikiNpcLookup.SecondaryEntry)CollectionsKt.first(value)).getName());
            Iterable iterable2 = value;
            String text2 = (String)obj;
            Collection list4 = new ArrayList();

            for (Object item3 : iterable2) {
               SkyBlockWikiNpcLookup.SecondaryEntry secondaryEntry2 = (SkyBlockWikiNpcLookup.SecondaryEntry)item3;
               Iterable items = secondaryEntry2.getItems();
               CollectionsKt.addAll(list4, items);
            }

            key2 = list4;
            iterable2 = value;
            List list5 = (List)key2;
            list4 = new ArrayList();

            for (Object item4 : iterable2) {
               SkyBlockWikiNpcLookup.SecondaryEntry secondaryEntry3 = (SkyBlockWikiNpcLookup.SecondaryEntry)item4;
               Iterable location = secondaryEntry3.getLocation();
               CollectionsKt.addAll(list4, location);
            }

            List list6 = (List)list4;
            List list7 = CollectionsKt.distinct(list6);
            SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot = new SkyBlockWikiNpcLookup.StateSnapshot(text2, list5, list7);
            map4.put(item6, stateSnapshot);
         }

         return map4;
      }
   }

   private Object executeAsyncAlt(KSerializer kSerializer, Function1 callback, Continuation continuation) {
      SkyBlockWikiNpcLookup.SecondaryAsyncContinuation secondaryAsyncContinuation;
      label40: {
         if (continuation instanceof SkyBlockWikiNpcLookup.SecondaryAsyncContinuation) {
            secondaryAsyncContinuation = (SkyBlockWikiNpcLookup.SecondaryAsyncContinuation)continuation;
            if ((secondaryAsyncContinuation.count & -2147483648) != 0) {
               secondaryAsyncContinuation.count -= Integer.MIN_VALUE;
               break label40;
            }
         }

         secondaryAsyncContinuation = new SkyBlockWikiNpcLookup.SecondaryAsyncContinuation(this, continuation);
      }

      Json json;
      DeserializationStrategy deserializationStrategy;
      Object httpStatement;
      label43: {
         Object result = secondaryAsyncContinuation.result;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (secondaryAsyncContinuation.count) {
            case 0:
               ResultKt.throwOnFailure(result);
               HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
               String str = "https://hypixelskyblock.minecraft.wiki/api.php";
               boolean flag = false;
               boolean matched = false;
               HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
               boolean matched2 = false;
               HttpRequestKt.url(httpRequestBuilder, str);
               boolean matched3 = false;
               UtilsKt.parameter(httpRequestBuilder, "format", "json");
               callback.invoke(httpRequestBuilder);
               boolean matched4 = false;
               httpRequestBuilder.setMethod(HttpMethod.Get);
               boolean matched5 = false;
               httpStatement = new HttpStatement(httpRequestBuilder, http_client);
               secondaryAsyncContinuation.state = kSerializer;
               secondaryAsyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(callback);
               secondaryAsyncContinuation.altState = SpillingKt.nullOutSpilledVariable(http_client);
               secondaryAsyncContinuation.fallbackState = SpillingKt.nullOutSpilledVariable(str);
               secondaryAsyncContinuation.extraState = SpillingKt.nullOutSpilledVariable(http_client);
               secondaryAsyncContinuation.auxState = SpillingKt.nullOutSpilledVariable(http_client);
               secondaryAsyncContinuation.extendedState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
               secondaryAsyncContinuation.deferredState = SpillingKt.nullOutSpilledVariable(http_client);
               secondaryAsyncContinuation.pendingState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
               secondaryAsyncContinuation.count = 1;
               httpStatement = ((((HttpStatement) httpStatement).execute(secondaryAsyncContinuation)));
               if (httpStatement == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               boolean matched6 = false;
               boolean matched7 = false;
               boolean matched8 = false;
               boolean matched9 = false;
               HttpRequestBuilder pendingState = (HttpRequestBuilder)secondaryAsyncContinuation.pendingState;
               HttpClient deferredState = (HttpClient)secondaryAsyncContinuation.deferredState;
               HttpRequestBuilder extendedState = (HttpRequestBuilder)secondaryAsyncContinuation.extendedState;
               HttpClient auxState = (HttpClient)secondaryAsyncContinuation.auxState;
               HttpClient extraState = (HttpClient)secondaryAsyncContinuation.extraState;
               String fallbackState = (String)secondaryAsyncContinuation.fallbackState;
               HttpClient altState = (HttpClient)secondaryAsyncContinuation.altState;
               callback = (Function1)secondaryAsyncContinuation.secondaryState;
               kSerializer = (KSerializer)secondaryAsyncContinuation.state;
               ResultKt.throwOnFailure(result);
               httpStatement = ((result));
               break;
            case 2:
               deserializationStrategy = (DeserializationStrategy)secondaryAsyncContinuation.extraState;
               json = (Json)secondaryAsyncContinuation.fallbackState;
               HttpResponse altState2 = (HttpResponse)secondaryAsyncContinuation.altState;
               callback = (Function1)secondaryAsyncContinuation.secondaryState;
               kSerializer = (KSerializer)secondaryAsyncContinuation.state;
               ResultKt.throwOnFailure(result);
               httpStatement = result;
               break label43;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         Object httpResponse = (httpStatement);
         if (!HttpStatusCodeKt.isSuccess(((HttpResponse) httpResponse).getStatus())) {
            String text2 = "HTTP " + ((HttpResponse) httpResponse).getStatus().getValue();
            throw new IllegalStateException(text2.toString());
         }

         Json json2 = NebulaRuntime.getJSON();
         deserializationStrategy = kSerializer;
         json = json2;
         secondaryAsyncContinuation.state = SpillingKt.nullOutSpilledVariable(kSerializer);
         secondaryAsyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(callback);
         secondaryAsyncContinuation.altState = SpillingKt.nullOutSpilledVariable(httpResponse);
         secondaryAsyncContinuation.fallbackState = json;
         secondaryAsyncContinuation.extraState = deserializationStrategy;
         secondaryAsyncContinuation.auxState = null;
         secondaryAsyncContinuation.extendedState = null;
         secondaryAsyncContinuation.deferredState = null;
         secondaryAsyncContinuation.pendingState = null;
         secondaryAsyncContinuation.count = 2;
         httpStatement = KotlinReflectBridge.HttpResponseKt_bodyAsText$default(((HttpResponse) httpResponse), null, secondaryAsyncContinuation, 1, null);
         if (httpStatement == coroutineSuspended) {
            return coroutineSuspended;
         }
      }

      Object obj = httpStatement;
      return json.decodeFromString(deserializationStrategy, (String)obj);
   }

   private String resolveText(String str) {
      return KotlinStringUtils.substringBefore(str, " (");
   }

   private String resolveTextSecondary(String str) {
      try {
      String text2 = this.resolveText(str).toLowerCase(Locale.ROOT);
      CharSequence text3 = text2;
      Appendable sb = new StringBuilder();
      int idx = 0;

      for (int i = text3.length(); idx < i; idx++) {
         char ch = text3.charAt(idx);
         if (Character.isLetterOrDigit(ch) || ch == ' ') {
            sb.append(ch);
         }
      }

      return StringsKt.trim(((StringBuilder)sb).toString()).toString();
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public static final Unit parseAction(String str, HttpRequestBuilder httpRequestBuilder) {
      UtilsKt.parameter(httpRequestBuilder, "action", "parse");
      UtilsKt.parameter(httpRequestBuilder, "page", str);
      UtilsKt.parameter(httpRequestBuilder, "prop", "wikitext");
      UtilsKt.parameter(httpRequestBuilder, "section", 0);
      UtilsKt.parameter(httpRequestBuilder, "redirects", 1);
      UtilsKt.parameter(httpRequestBuilder, "formatversion", 2);
      return Unit.INSTANCE;
   }

   public static final Unit resolveAction(HttpRequestBuilder httpRequestBuilder) {
      UtilsKt.parameter(httpRequestBuilder, "action", "bucket");
      UtilsKt.parameter(httpRequestBuilder, "query", "bucket('npcs').select('name','x','y','z','location').limit(5000).run()");
      return Unit.INSTANCE;
   }

   public static final Object executeAsync(SkyBlockWikiNpcLookup skyBlockWikiNpcLookup, String str, int idx, Continuation continuation) {
      return skyBlockWikiNpcLookup.executeAsync(str, idx, continuation);
   }

   public static final Object executeAsyncExtra(SkyBlockWikiNpcLookup skyBlockWikiNpcLookup, String str, Continuation continuation) {
      return skyBlockWikiNpcLookup.executeAsyncAlt(str, continuation);
   }

   public static final Object executeAsyncExtra(SkyBlockWikiNpcLookup skyBlockWikiNpcLookup, Continuation continuation) {
      return skyBlockWikiNpcLookup.executeAsync(continuation);
   }

   public static final Object executeAsyncAlt(SkyBlockWikiNpcLookup skyBlockWikiNpcLookup, KSerializer kSerializer, Function1 callback, Continuation continuation) {
      return skyBlockWikiNpcLookup.executeAsyncAlt(kSerializer, callback, continuation);
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to("Hub Island", SkyBlockProfileTracker.Stage.HUB),
         TuplesKt.to("Dark Auction", SkyBlockProfileTracker.Stage.DARK_AUCTION),
         TuplesKt.to("The Garden", SkyBlockProfileTracker.Stage.GARDEN),
         TuplesKt.to("Private Island", SkyBlockProfileTracker.Stage.PRIVATE_ISLAND),
         TuplesKt.to("The Barn", SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND),
         TuplesKt.to("Mushroom Desert", SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND),
         TuplesKt.to("The Park", SkyBlockProfileTracker.Stage.THE_PARK),
         TuplesKt.to("Galatea", SkyBlockProfileTracker.Stage.GALATEA),
         TuplesKt.to("Torrhus Canyon", SkyBlockProfileTracker.Stage.TORRHUS_CANYON),
         TuplesKt.to("Spider's Den", SkyBlockProfileTracker.Stage.SPIDERS_DEN),
         TuplesKt.to("Arachne's Burrow", SkyBlockProfileTracker.Stage.SPIDERS_DEN),
         TuplesKt.to("Blazing Fortress", SkyBlockProfileTracker.Stage.BLAZING_FORTRESS),
         TuplesKt.to("The End", SkyBlockProfileTracker.Stage.THE_END),
         TuplesKt.to("Crimson Isle", SkyBlockProfileTracker.Stage.CRIMSON_ISLE),
         TuplesKt.to("Kuudra's Hollow", SkyBlockProfileTracker.Stage.KUUDRAS_HOLLOW),
         TuplesKt.to("Gold Mine", SkyBlockProfileTracker.Stage.GOLD_MINE),
         TuplesKt.to("Deep Caverns", SkyBlockProfileTracker.Stage.DEEP_CAVERNS),
         TuplesKt.to("Dwarven Mines", SkyBlockProfileTracker.Stage.DWARVEN_MINES),
         TuplesKt.to("Crystal Hollows", SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS),
         TuplesKt.to("Dragon's Lair (Crystal Hollows)", SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS),
         TuplesKt.to("Backwater Bayou", SkyBlockProfileTracker.Stage.BACKWATER_BAYOU),
         TuplesKt.to("Lotus Atoll", SkyBlockProfileTracker.Stage.LOTUS_ATOLL),
         TuplesKt.to("Dungeon Hub", SkyBlockProfileTracker.Stage.DUNGEON_HUB),
         TuplesKt.to("Catacombs", SkyBlockProfileTracker.Stage.DUNGEON),
         TuplesKt.to("Jerry's Workshop", SkyBlockProfileTracker.Stage.WINTER_ISLAND),
         TuplesKt.to("Rift Dimension", SkyBlockProfileTracker.Stage.THE_RIFT),
         TuplesKt.to("Critter Safari", SkyBlockProfileTracker.Stage.SAFARI)
      };
      entries = MapsKt.mapOf(pairs);
   }

   @Serializable
   public static final class EntryAlt {
      public static final SkyBlockWikiNpcLookup.EntryAlt.Companion COMPANION = new SkyBlockWikiNpcLookup.EntryAlt.Companion(null);
      public final List bucket;
      @JvmField
      public static final Lazy[] childSerializers;

      public EntryAlt(List bucket2) {
         this.bucket = bucket2;
      }

      public EntryAlt(List list, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            list = null;
         }

         this(list);
      }

      public final List getBucket() {
         return this.bucket;
      }

      @JvmStatic
      public static final void writeSelf(SkyBlockWikiNpcLookup.EntryAlt entryAlt, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = childSerializers;
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (entryAlt.bucket != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), entryAlt.bucket);
         }
      }

      public EntryAlt(int idx, List list, SerializationConstructorMarker serializationMarker) {
         if ((0 & idx) != 0) {
            PluginExceptionsKt.throwMissingFieldException(idx, 0, SkyBlockWikiNpcLookup.EntryAlt.Serializer.INSTANCE.getDescriptor());
         }

         super();
         if ((idx & 1) == 0) {
            this.bucket = null;
         } else {
            this.bucket = list;
         }
      }

      public EntryAlt() {
         this(null, 1, null);
      }

      public static final KSerializer createSerializer() {
         return new ArrayListSerializer(SkyBlockWikiNpcLookup.SecondaryEntry.Serializer.INSTANCE);
      }

      public static final Lazy[] getChildSerializers() {
         return childSerializers;
      }

      static {
         Lazy[] lazys = new Lazy[]{LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SkyBlockWikiNpcLookup.EntryAlt::createSerializer))};
         childSerializers = lazys;
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final SkyBlockWikiNpcLookup.EntryAlt.Serializer INSTANCE = new SkyBlockWikiNpcLookup.EntryAlt.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, SkyBlockWikiNpcLookup.EntryAlt entryAlt) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            SkyBlockWikiNpcLookup.EntryAlt.writeSelf(entryAlt, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final SkyBlockWikiNpcLookup.EntryAlt deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            byte sizeDp = 0;
            List list = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] childSerializers2 = SkyBlockWikiNpcLookup.EntryAlt.getChildSerializers();
            if (compositeDecoder.decodeSequentially()) {
               list = (List)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), list);
               sizeDp |= 1;
            } else {
               while (flag) {
                  int idx = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (idx) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        list = (List)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), list);
                        sizeDp |= 1;
                        break;
                     default:
                        throw new UnknownFieldException(idx);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new SkyBlockWikiNpcLookup.EntryAlt(sizeDp, list, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] childSerializers2 = SkyBlockWikiNpcLookup.EntryAlt.getChildSerializers();
            return new KSerializer[]{BuiltinSerializersKt.getNullable((KSerializer)childSerializers2[0].getValue())};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (SkyBlockWikiNpcLookup.EntryAlt)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.qol.features.NpcWiki.NpcTable", INSTANCE, 1
            );
            pluginGeneratedSerialDescriptor.addElement("bucket", true);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer createSerializer() {
            return SkyBlockWikiNpcLookup.EntryAlt.Serializer.INSTANCE;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public static final class AsyncContinuation extends ContinuationImpl {
      public Object state;
      public Object result;
      public final SkyBlockWikiNpcLookup this$0;
      public int count;

      public AsyncContinuation(SkyBlockWikiNpcLookup this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.count |= Integer.MIN_VALUE;
         return SkyBlockWikiNpcLookup.executeAsyncExtra(this.this$0, null, this);
      }
   }

   @Serializable
   public static final class Helper {
      public final String title;
      public final String wikitext;

      public final String getTitle() {
         return this.title;
      }

      public final String getWikitext() {
         return this.wikitext;
      }

      @JvmStatic
      public static final void writeSelf(SkyBlockWikiNpcLookup.Helper helper, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         compositeEncoder.encodeStringElement(serialDescriptor, 0, helper.title);
         compositeEncoder.encodeStringElement(serialDescriptor, 1, helper.wikitext);
      }

      public Helper(int idx, String title2, String wikitext2, SerializationConstructorMarker serializationMarker) {
         if (3 != (3 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 3, SkyBlockWikiNpcLookup.Helper.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.title = title2;
         this.wikitext = wikitext2;
      }


      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final SkyBlockWikiNpcLookup.Helper.Serializer INSTANCE = new SkyBlockWikiNpcLookup.Helper.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, SkyBlockWikiNpcLookup.Helper helper) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            SkyBlockWikiNpcLookup.Helper.writeSelf(helper, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final SkyBlockWikiNpcLookup.Helper deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            String str = null;
            String text2 = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            if (compositeDecoder.decodeSequentially()) {
               str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
               idx |= 1;
               text2 = compositeDecoder.decodeStringElement(serialDescriptor, 1);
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
                        text2 = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                        idx |= 2;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new SkyBlockWikiNpcLookup.Helper(idx, str, text2, null);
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
            this.serializeTyped(encoder, (SkyBlockWikiNpcLookup.Helper)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.modules.impl.qol.features.NpcWiki.Page", INSTANCE, 2);
            pluginGeneratedSerialDescriptor.addElement("title", false);
            pluginGeneratedSerialDescriptor.addElement("wikitext", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }
   }

   @Serializable
   public static final class SecondaryHelper {
      public static final SkyBlockWikiNpcLookup.SecondaryHelper.Companion COMPANION = new SkyBlockWikiNpcLookup.SecondaryHelper.Companion(null);
      public final SkyBlockWikiNpcLookup.Helper parse;

      public SecondaryHelper(SkyBlockWikiNpcLookup.Helper parse2) {
         this.parse = parse2;
      }

      public SecondaryHelper(SkyBlockWikiNpcLookup.Helper helper, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            helper = null;
         }

         this(helper);
      }

      public final SkyBlockWikiNpcLookup.Helper getParse() {
         return this.parse;
      }

      @JvmStatic
      public static final void writeSelf(SkyBlockWikiNpcLookup.SecondaryHelper secondaryHelper, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (secondaryHelper.parse != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, SkyBlockWikiNpcLookup.Helper.Serializer.INSTANCE, secondaryHelper.parse);
         }
      }

      public SecondaryHelper(int idx, SkyBlockWikiNpcLookup.Helper helper, SerializationConstructorMarker serializationMarker) {
         if ((0 & idx) != 0) {
            PluginExceptionsKt.throwMissingFieldException(idx, 0, SkyBlockWikiNpcLookup.SecondaryHelper.Serializer.INSTANCE.getDescriptor());
         }

         super();
         if ((idx & 1) == 0) {
            this.parse = null;
         } else {
            this.parse = helper;
         }
      }

      public SecondaryHelper() {
         this(null, 1, null);
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer createSerializer() {
            return SkyBlockWikiNpcLookup.SecondaryHelper.Serializer.INSTANCE;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final SkyBlockWikiNpcLookup.SecondaryHelper.Serializer INSTANCE = new SkyBlockWikiNpcLookup.SecondaryHelper.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, SkyBlockWikiNpcLookup.SecondaryHelper secondaryHelper) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            SkyBlockWikiNpcLookup.SecondaryHelper.writeSelf(secondaryHelper, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final SkyBlockWikiNpcLookup.SecondaryHelper deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            byte sizeDp = 0;
            SkyBlockWikiNpcLookup.Helper helper = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            if (compositeDecoder.decodeSequentially()) {
               helper = (SkyBlockWikiNpcLookup.Helper)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, SkyBlockWikiNpcLookup.Helper.Serializer.INSTANCE, helper);
               sizeDp |= 1;
            } else {
               while (flag) {
                  int idx = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (idx) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        helper = (SkyBlockWikiNpcLookup.Helper)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, SkyBlockWikiNpcLookup.Helper.Serializer.INSTANCE, helper);
                        sizeDp |= 1;
                        break;
                     default:
                        throw new UnknownFieldException(idx);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new SkyBlockWikiNpcLookup.SecondaryHelper(sizeDp, helper, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            return new KSerializer[]{BuiltinSerializersKt.getNullable(SkyBlockWikiNpcLookup.Helper.Serializer.INSTANCE)};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (SkyBlockWikiNpcLookup.SecondaryHelper)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.qol.features.NpcWiki.ParseResponse", INSTANCE, 1
            );
            pluginGeneratedSerialDescriptor.addElement("parse", true);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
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
      public Object extendedState;
      public Object deferredState;
      public Object pendingState;
      public Object result;
      public final SkyBlockWikiNpcLookup this$0;
      public int count;

      public SecondaryAsyncContinuation(SkyBlockWikiNpcLookup this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.count |= Integer.MIN_VALUE;
         return SkyBlockWikiNpcLookup.executeAsyncAlt(this.this$0, null, null, this);
      }
   }

   public static final class AltAsyncContinuation extends ContinuationImpl {
      public Object state;
      public Object secondaryState;
      public Object result;
      public final SkyBlockWikiNpcLookup this$0;
      public int count;

      public AltAsyncContinuation(SkyBlockWikiNpcLookup this0, Continuation continuation) {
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

   @Serializable
   public static final class SecondaryEntry {
      public final String name;
      public final List x;
      public final List y;
      public final List z;
      public final List location;
      @JvmField
      public static final Lazy[] childSerializers;

      public SecondaryEntry(String name2, List x2, List y2, List z2, List location2) {
         this.name = name2;
         this.x = x2;
         this.y = y2;
         this.z = z2;
         this.location = location2;
      }

      public SecondaryEntry(String str, List list, List list2, List list3, List list4, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            str = "";
         }

         if ((idx & 2) != 0) {
            list = CollectionsKt.emptyList();
         }

         if ((idx & 4) != 0) {
            list2 = CollectionsKt.emptyList();
         }

         if ((idx & 8) != 0) {
            list3 = CollectionsKt.emptyList();
         }

         if ((idx & 16) != 0) {
            list4 = CollectionsKt.emptyList();
         }

         this(str, list, list2, list3, list4);
      }

      public final String getName() {
         return this.name;
      }

      public final List getLocation() {
         return this.location;
      }

      public final List getItems() {
         int count = this.x.size();
         int[] idxs = new int[]{this.y.size(), this.z.size(), this.location.size()};
         int idx = ComparisonsKt.minOf(count, idxs);
         ArrayList list = new ArrayList(idx);

         for (int i = 0; i < idx; i++) {
            list.add(
               new SkyBlockWikiNpcLookup.PositionState(
                  (String)this.location.get(i),
                  new Vec3(
                     ((Number)this.x.get(i)).doubleValue(),
                     ((Number)this.y.get(i)).doubleValue(),
                     ((Number)this.z.get(i)).doubleValue()
                  )
               )
            );
         }

         return list;
      }

      @JvmStatic
      public static final void writeSelf(SkyBlockWikiNpcLookup.SecondaryEntry secondaryEntry, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = childSerializers;
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!Objects.equals(secondaryEntry.name, ""))) {
            compositeEncoder.encodeStringElement(serialDescriptor, 0, secondaryEntry.name);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(secondaryEntry.x, CollectionsKt.emptyList()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), secondaryEntry.x);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(secondaryEntry.y, CollectionsKt.emptyList()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), secondaryEntry.y);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(secondaryEntry.z, CollectionsKt.emptyList()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), secondaryEntry.z);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (!Objects.equals(secondaryEntry.location, CollectionsKt.emptyList()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 4, (SerializationStrategy)lazys[4].getValue(), secondaryEntry.location);
         }
      }

      public SecondaryEntry(int idx, String str, List list, List list2, List list3, List list4, SerializationConstructorMarker serializationMarker) {
         if ((0 & idx) != 0) {
            PluginExceptionsKt.throwMissingFieldException(idx, 0, SkyBlockWikiNpcLookup.SecondaryEntry.Serializer.INSTANCE.getDescriptor());
         }

         super();
         if ((idx & 1) == 0) {
            this.name = "";
         } else {
            this.name = str;
         }

         if ((idx & 2) == 0) {
            this.x = CollectionsKt.emptyList();
         } else {
            this.x = list;
         }

         if ((idx & 4) == 0) {
            this.y = CollectionsKt.emptyList();
         } else {
            this.y = list2;
         }

         if ((idx & 8) == 0) {
            this.z = CollectionsKt.emptyList();
         } else {
            this.z = list3;
         }

         if ((idx & 16) == 0) {
            this.location = CollectionsKt.emptyList();
         } else {
            this.location = list4;
         }
      }

      public SecondaryEntry() {
         this(null, null, null, null, null, 31, null);
      }

      public static final KSerializer createSerializer() {
         return new ArrayListSerializer(DoubleSerializer.INSTANCE);
      }

      public static final KSerializer createSerializerSecondary() {
         return new ArrayListSerializer(DoubleSerializer.INSTANCE);
      }

      public static final KSerializer createSerializerAlt() {
         return new ArrayListSerializer(DoubleSerializer.INSTANCE);
      }

      public static final KSerializer createSerializerFallback() {
         return new ArrayListSerializer(StringSerializer.INSTANCE);
      }

      public static final Lazy[] getChildSerializers() {
         return childSerializers;
      }

      static {
         Lazy[] lazys = new Lazy[]{
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SkyBlockWikiNpcLookup.SecondaryEntry::createSerializer)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SkyBlockWikiNpcLookup.SecondaryEntry::createSerializerSecondary)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SkyBlockWikiNpcLookup.SecondaryEntry::createSerializerAlt)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SkyBlockWikiNpcLookup.SecondaryEntry::createSerializerFallback))
         };
         childSerializers = lazys;
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final SkyBlockWikiNpcLookup.SecondaryEntry.Serializer INSTANCE = new SkyBlockWikiNpcLookup.SecondaryEntry.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, SkyBlockWikiNpcLookup.SecondaryEntry secondaryEntry) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            SkyBlockWikiNpcLookup.SecondaryEntry.writeSelf(secondaryEntry, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final SkyBlockWikiNpcLookup.SecondaryEntry deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            String str = null;
            List list = null;
            List list2 = null;
            List list3 = null;
            List list4 = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] childSerializers2 = SkyBlockWikiNpcLookup.SecondaryEntry.getChildSerializers();
            if (compositeDecoder.decodeSequentially()) {
               str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
               idx |= 1;
               list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
               idx |= 2;
               list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list2);
               idx |= 4;
               list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), list3);
               idx |= 8;
               list4 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list4);
               idx |= 16;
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
                        list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
                        idx |= 2;
                        break;
                     case 2:
                        list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list2);
                        idx |= 4;
                        break;
                     case 3:
                        list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), list3);
                        idx |= 8;
                        break;
                     case 4:
                        list4 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list4);
                        idx |= 16;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new SkyBlockWikiNpcLookup.SecondaryEntry(idx, str, list, list2, list3, list4, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] childSerializers2 = SkyBlockWikiNpcLookup.SecondaryEntry.getChildSerializers();
            return new KSerializer[]{
               StringSerializer.INSTANCE,
               (KSerializer)childSerializers2[1].getValue(),
               (KSerializer)childSerializers2[2].getValue(),
               (KSerializer)childSerializers2[3].getValue(),
               (KSerializer)childSerializers2[4].getValue()
            };
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (SkyBlockWikiNpcLookup.SecondaryEntry)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.modules.impl.qol.features.NpcWiki.Row", INSTANCE, 5);
            pluginGeneratedSerialDescriptor.addElement("name", true);
            pluginGeneratedSerialDescriptor.addElement("x", true);
            pluginGeneratedSerialDescriptor.addElement("y", true);
            pluginGeneratedSerialDescriptor.addElement("z", true);
            pluginGeneratedSerialDescriptor.addElement("location", true);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

   }

   public static final class PositionState {
      public final String text;
      public final Vec3 position;
      public static final int count;

      public static int resolveCount() {
         return 106;
      }

      public final String getText() {
         return this.text;
      }



      public final Vec3 getPosition() {
         return this.position;
      }

      public PositionState(String text2, Vec3 position2) {
         this.text = text2;
         this.position = position2;
      }

      static {
         if (resolveCount() == 0) {
         }

         count = 8;
      }
   }

   public static final class FallbackAsyncContinuation extends ContinuationImpl {
      public Object state;
      public Object secondaryState;
      public Object altState;
      public int count;
      public Object result;
      public final SkyBlockWikiNpcLookup this$0;
      public int secondaryCount;

      public FallbackAsyncContinuation(SkyBlockWikiNpcLookup this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.secondaryCount |= Integer.MIN_VALUE;
         return SkyBlockWikiNpcLookup.executeAsync(this.this$0, null, 0, this);
      }
   }

   public static final class StateSnapshot {
      public final String text;
      public final List items;
      public final List secondaryItems;

      public final String getText() {
         return this.text;
      }

      public final List getSecondaryItems() {
         return this.secondaryItems;
      }

      public final List getItems() {
         return this.items;
      }

      public StateSnapshot(String text2, List items2, List secondaryItems2) {
         this.text = text2;
         this.items = items2;
         this.secondaryItems = secondaryItems2;
      }
   }

   public static final class ExtraAsyncContinuation extends ContinuationImpl {
      public Object result;
      public final SkyBlockWikiNpcLookup this$0;
      public int count;

      public ExtraAsyncContinuation(SkyBlockWikiNpcLookup this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.count |= Integer.MIN_VALUE;
         return SkyBlockWikiNpcLookup.executeAsyncExtra(this.this$0, this);
      }
   }
}
