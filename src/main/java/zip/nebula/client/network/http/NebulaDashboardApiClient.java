package zip.nebula.client.network.http;

import com.github.benmanes.caffeine.cache.Caffeine;
import io.ktor.client.HttpClient;
import io.ktor.client.call.HttpClientCall;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.UtilsKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMessageBuilder;
import io.ktor.http.HttpMethod;
import io.ktor.util.reflect.TypeInfo;
import java.time.Duration;
import java.util.List;
import kotlin.Result;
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
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.SupervisorKt;
import kotlinx.datetime.TimeZone;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.json.Json;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.assets.AssetRepository;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.dto.feature.ChangelogResponse;
import zip.nebula.client.network.dto.telemetry.LeaderboardResponse;
import zip.nebula.client.network.dto.feature.ProfileChangelog;
import zip.nebula.client.network.dto.telemetry.ProfileDashboardData;
import zip.nebula.client.network.dto.telemetry.ProfileLeaderboardSummary;
import zip.nebula.client.network.dto.telemetry.Statistics;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NebulaDashboardApiClient {
   public static final NebulaDashboardApiClient INSTANCE = new NebulaDashboardApiClient();
   public static final Duration duration = Duration.ofMinutes(2L);
   public static final com.github.benmanes.caffeine.cache.Cache entryCache = Caffeine.newBuilder().maximumSize(8L).expireAfterWrite(duration).build();
   public static final com.github.benmanes.caffeine.cache.Cache secondaryEntryCache = Caffeine.newBuilder().maximumSize(8L).expireAfterWrite(duration).build();
   public static final com.github.benmanes.caffeine.cache.Cache altEntryCache = Caffeine.newBuilder().maximumSize(1L).expireAfterWrite(duration).build();

   public static final ProfileChangelog resolveEntry(ChangelogResponse changelogResponse) {
      String str;
      String text2;
      String text3;
      label50: {
         text2 = changelogResponse.getId();
         text3 = changelogResponse.getVersion();
         str = changelogResponse.getTitle();
         if (str != null) {
            String text4 = str;
            String text5 = text3;
            String text6 = text2;
            boolean flag = !StringsKt.isBlank(text4);
            text2 = text6;
            text3 = text5;
            str = flag ? text4 : null;
            if ((flag ? text4 : null) != null) {
               break label50;
            }
         }

         str = "NebulaClient " + changelogResponse.getVersion();
      }

      String description = changelogResponse.getDescription();
      if (description != null) {
         String text7 = description;
         String text8 = str;
         String text9 = text3;
         String text10 = text2;
         boolean matched = !StringsKt.isBlank(text7);
         text2 = text10;
         text3 = text9;
         str = text8;
         description = matched ? text7 : null;
      } else {
         description = null;
      }

      String content = changelogResponse.getContent();
      if (content == null) {
         content = "";
      }

      String publishedAt = changelogResponse.getPublishedAt();
      if (publishedAt == null) {
         publishedAt = changelogResponse.getCreatedAt();
      }

      String text11 = publishedAt;
      String text12 = content;
      String text13 = description;
      String text14 = str;
      String text15 = text3;
      String text16 = text2;
      return new ProfileChangelog(text16, text15, text14, text13, text12, text11);
   }

   public static final String resolveText(NebulaDashboardApiClient nebulaDashboardApiClient, Throwable ex, String str) {
      return nebulaDashboardApiClient.resolveText(ex, str);
   }

   public static final Object executeAsync(NebulaDashboardApiClient nebulaDashboardApiClient, Continuation continuation) {
      return nebulaDashboardApiClient.executeAsync(continuation);
   }

   private String resolveText(Throwable ex, String str) {
      String message = ex.getMessage();
      if (message != null) {
         String text2 = message;
         message = !StringsKt.isBlank(text2) ? text2 : null;
         if (message != null) {
            String text3 = message;
            message = "Could not load " + str + ": " + text3;
            if ("Could not load " + str + ": " + text3 != null) {
               return message;
            }
         }
      }

      return "Could not load " + str;
   }

   private Object executeAsyncAlt(String str, Continuation continuation) {
      Statistics stats = zip.nebula.client.network.telemetry.LocalStatisticsStore.INSTANCE.getSnapshot();
      if (str != null) {
         entryCache.put(str, stats);
      }
      return stats;
   }

   public static final Object executeAsync(NebulaDashboardApiClient nebulaDashboardApiClient, String str, Continuation continuation) {
      return nebulaDashboardApiClient.executeAsyncAlt(str, continuation);
   }

   private Object executeAsyncSecondary(String str, Continuation continuation) {
      ProfileLeaderboardSummary summary = zip.nebula.client.network.telemetry.LocalStatisticsStore.INSTANCE.getLeaderboardSummary();
      if (str != null) {
         secondaryEntryCache.put(str, summary);
      }
      return summary;
   }

   public final Object executeAsyncExtra(boolean flag, Continuation continuation) {
      return SupervisorKt.supervisorScope(new NebulaDashboardApiClient.StatisticsTask(flag, null), continuation);
   }

   public final void setLatest(String str) {
      entryCache.invalidate(str);
      secondaryEntryCache.invalidate(str);
      altEntryCache.invalidate("latest");
   }

   public static final boolean canHandleChangelogResponse(ChangelogResponse changelogResponse) {
      if (changelogResponse.isPublished()) {
         CharSequence content = changelogResponse.getContent();
         if (content != null && !StringsKt.isBlank(content)) {
            return true;
         }
      }

      return false;
   }

   private Object executeAsync(Continuation continuation) {
      List<ProfileChangelog> changelogs = zip.nebula.client.network.telemetry.LocalStatisticsStore.INSTANCE.getChangelogs();
      altEntryCache.put("latest", changelogs);
      return changelogs;
   }

   public static final Object executeAsyncSecondary(NebulaDashboardApiClient nebulaDashboardApiClient, String str, Continuation continuation) {
      return nebulaDashboardApiClient.executeAsyncSecondary(str, continuation);
   }

   public static final class StatisticsTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public Object secondaryState;
      public Object altState;
      public Object fallbackState;
      public Object extraState;
      public Object auxState;
      public int label;
      public Object receiver;
      public final boolean enabled;

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((NebulaDashboardApiClient.StatisticsTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object item;
         Object item2;
         Object item3;
         label66: {
            CoroutineScope scope;
            Object item4;
            String str;
            Deferred deferred;
            Deferred deferred2;
            Deferred deferred3;
            label65: {
               scope = (CoroutineScope)this.receiver;
               item4 = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     str = NebulaClient.INSTANCE.getUserProfile().getLabel();
                     if (this.enabled) {
                        NebulaDashboardApiClient.INSTANCE.setLatest(str);
                     }

                     deferred = CoroutineUtils.async(scope, new NebulaDashboardApiClient.StatisticsTask.AltAsyncTask(str, null));
                     deferred2 = CoroutineUtils.async(scope, new NebulaDashboardApiClient.StatisticsTask.AsyncTask(str, null));
                     deferred3 = CoroutineUtils.async(scope, new NebulaDashboardApiClient.StatisticsTask.SecondaryAsyncTask(null));
                     Continuation continuation = this;
                     this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                     this.state = SpillingKt.nullOutSpilledVariable(str);
                     this.secondaryState = SpillingKt.nullOutSpilledVariable(deferred);
                     this.altState = deferred2;
                     this.fallbackState = deferred3;
                     this.label = 1;
                     item3 = deferred.await(continuation);
                     if (item3 == item4) {
                        return item4;
                     }
                     break;
                  case 1:
                     deferred3 = (Deferred)this.fallbackState;
                     deferred2 = (Deferred)this.altState;
                     deferred = (Deferred)this.secondaryState;
                     str = (String)this.state;
                     ResultKt.throwOnFailure(obj);
                     item3 = obj;
                     break;
                  case 2:
                     item = this.extraState;
                     deferred3 = (Deferred)this.fallbackState;
                     deferred2 = (Deferred)this.altState;
                     deferred = (Deferred)this.secondaryState;
                     str = (String)this.state;
                     ResultKt.throwOnFailure(obj);
                     item3 = obj;
                     break label65;
                  case 3:
                     item2 = this.auxState;
                     item = this.extraState;
                     deferred3 = (Deferred)this.fallbackState;
                     deferred2 = (Deferred)this.altState;
                     deferred = (Deferred)this.secondaryState;
                     str = (String)this.state;
                     ResultKt.throwOnFailure(obj);
                     item3 = obj;
                     break label66;
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               item = KotlinReflectBridge.Result_unbox_impl((Result)item3);
               Continuation continuation2 = this;
               this.receiver = SpillingKt.nullOutSpilledVariable(scope);
               this.state = SpillingKt.nullOutSpilledVariable(str);
               this.secondaryState = SpillingKt.nullOutSpilledVariable(deferred);
               this.altState = SpillingKt.nullOutSpilledVariable(deferred2);
               this.fallbackState = deferred3;
               this.extraState = item;
               this.label = 2;
               item3 = deferred2.await(continuation2);
               if (item3 == item4) {
                  return item4;
               }
            }

            item2 = KotlinReflectBridge.Result_unbox_impl((Result)item3);
            Continuation continuation3 = this;
            this.receiver = SpillingKt.nullOutSpilledVariable(scope);
            this.state = SpillingKt.nullOutSpilledVariable(str);
            this.secondaryState = SpillingKt.nullOutSpilledVariable(deferred);
            this.altState = SpillingKt.nullOutSpilledVariable(deferred2);
            this.fallbackState = SpillingKt.nullOutSpilledVariable(deferred3);
            this.extraState = item;
            this.auxState = item2;
            this.label = 3;
            item3 = deferred3.await(continuation3);
            if (item3 == item4) {
               return item4;
            }
         }

         Object item5 = KotlinReflectBridge.Result_unbox_impl((Result)item3);
         item3 = (Statistics)(KotlinResultUtils.isFailure(item) ? null : item);
         ProfileLeaderboardSummary profileLeaderboardSummary = (ProfileLeaderboardSummary)(KotlinResultUtils.isFailure(item2) ? null : item2);
         List list = CollectionsKt.emptyList();
         List list2 = (List)(KotlinResultUtils.isFailure(item5) ? list : item5);
         List listBuilder = CollectionsKt.createListBuilder();
         List list3 = list2;
         ProfileLeaderboardSummary profileLeaderboardSummary2 = profileLeaderboardSummary;
         Statistics statistics = (Statistics)item3;
         item3 = KotlinResultUtils.exceptionOrNull(item);
         if (item3 != null) {
            Throwable ex = (Throwable)item3;
            Boolean.valueOf(listBuilder.add(NebulaDashboardApiClient.resolveText(NebulaDashboardApiClient.INSTANCE, ex, "statistics")));
         }

         item3 = KotlinResultUtils.exceptionOrNull(item2);
         if (item3 != null) {
            Throwable ex2 = (Throwable)item3;
            Boolean.valueOf(listBuilder.add(NebulaDashboardApiClient.resolveText(NebulaDashboardApiClient.INSTANCE, ex2, "leaderboard")));
         }

         item3 = KotlinResultUtils.exceptionOrNull(item5);
         if (item3 != null) {
            Throwable ex3 = (Throwable)item3;
            listBuilder.add(NebulaDashboardApiClient.resolveText(NebulaDashboardApiClient.INSTANCE, ex3, "changelogs"));
         }

         List list4 = CollectionsKt.build(listBuilder);
         return new ProfileDashboardData(statistics, profileLeaderboardSummary2, list3, list4);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public StatisticsTask(boolean enabled2, Continuation continuation) {
         super(2, continuation);
         this.enabled = enabled2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         NebulaDashboardApiClient.StatisticsTask statisticsTask = new NebulaDashboardApiClient.StatisticsTask(this.enabled, continuation);
         statisticsTask.receiver = obj;
         return statisticsTask;
      }

      public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public Object state;
         public int label;
         public Object receiver;
         public final String text;

         // $VF: Handled exception range with multiple entry points by splitting it
         // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
         @Override
         public final Object invokeSuspend(Object obj) {
            Object ex;
            label36: {
               CoroutineScope receiver2 = (CoroutineScope)this.receiver;
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     CoroutineScope scope = receiver2;
                     String text2 = this.text;

                     try {
                        this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.state = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        ex = NebulaDashboardApiClient.executeAsyncSecondary(NebulaDashboardApiClient.INSTANCE, text2, this);
                     } catch (Throwable throwable) {
                        ex = throwable;
                        break label36;
                     }

                     if (ex == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     boolean flag = false;
                     CoroutineScope state2 = (CoroutineScope)this.state;

                     try {
                        ResultKt.throwOnFailure(obj);
                        ex = obj;
                        break;
                     } catch (Throwable throwable2) {
                        ex = throwable2;
                        break label36;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               try {
                  Object item = KotlinResultUtils.of((ProfileLeaderboardSummary)(ex));
                  return KotlinStdlib.resultBox(item);
               } catch (Throwable throwable3) {
                  ex = throwable3;
               }
            }

            Throwable ex2 = ((Throwable) ex);
            Object item2 = KotlinResultUtils.of(ResultKt.createFailure(ex2));
            return KotlinStdlib.resultBox(item2);
         }

         public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((NebulaDashboardApiClient.StatisticsTask.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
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
            NebulaDashboardApiClient.StatisticsTask.AsyncTask asyncTask = new NebulaDashboardApiClient.StatisticsTask.AsyncTask(this.text, continuation);
            asyncTask.receiver = obj;
            return asyncTask;
         }
      }

      public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public Object state;
         public int label;
         public Object receiver;

         public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((NebulaDashboardApiClient.StatisticsTask.SecondaryAsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         // $VF: Handled exception range with multiple entry points by splitting it
         // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
         @Override
         public final Object invokeSuspend(Object obj) {
            Object ex;
            label36: {
               CoroutineScope receiver2 = (CoroutineScope)this.receiver;
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     CoroutineScope scope = receiver2;

                     try {
                        this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.state = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        ex = NebulaDashboardApiClient.executeAsync(NebulaDashboardApiClient.INSTANCE, this);
                     } catch (Throwable throwable) {
                        ex = throwable;
                        break label36;
                     }

                     if (ex == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     boolean flag = false;
                     CoroutineScope state2 = (CoroutineScope)this.state;

                     try {
                        ResultKt.throwOnFailure(obj);
                        ex = obj;
                        break;
                     } catch (Throwable throwable2) {
                        ex = throwable2;
                        break label36;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               try {
                  Object item = KotlinResultUtils.of((List)ex);
                  return KotlinStdlib.resultBox(item);
               } catch (Throwable throwable3) {
                  ex = throwable3;
               }
            }

            Throwable ex2 = (Throwable)ex;
            Object item2 = KotlinResultUtils.of(ResultKt.createFailure(ex2));
            return KotlinStdlib.resultBox(item2);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
         }

         public SecondaryAsyncTask(Continuation continuation) {
            super(2, continuation);
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            NebulaDashboardApiClient.StatisticsTask.SecondaryAsyncTask secondaryAsyncTask = new NebulaDashboardApiClient.StatisticsTask.SecondaryAsyncTask(continuation);
            secondaryAsyncTask.receiver = obj;
            return secondaryAsyncTask;
         }
      }

      public static final class AltAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public Object state;
         public int label;
         public Object receiver;
         public final String text;

         // $VF: Handled exception range with multiple entry points by splitting it
         // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
         @Override
         public final Object invokeSuspend(Object obj) {
            Object ex;
            label36: {
               CoroutineScope receiver2 = (CoroutineScope)this.receiver;
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     CoroutineScope scope = receiver2;
                     String text2 = this.text;

                     try {
                        this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.state = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        ex = NebulaDashboardApiClient.executeAsync(NebulaDashboardApiClient.INSTANCE, text2, this);
                     } catch (Throwable throwable) {
                        ex = throwable;
                        break label36;
                     }

                     if (ex == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     boolean flag = false;
                     CoroutineScope state2 = (CoroutineScope)this.state;

                     try {
                        ResultKt.throwOnFailure(obj);
                        ex = obj;
                        break;
                     } catch (Throwable throwable2) {
                        ex = throwable2;
                        break label36;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               try {
                  Object item = KotlinResultUtils.of((Statistics)(ex));
                  return KotlinStdlib.resultBox(item);
               } catch (Throwable throwable3) {
                  ex = throwable3;
               }
            }

            Throwable ex2 = ((Throwable) ex);
            Object item2 = KotlinResultUtils.of(ResultKt.createFailure(ex2));
            return KotlinStdlib.resultBox(item2);
         }

         public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((NebulaDashboardApiClient.StatisticsTask.AltAsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
         }

         public AltAsyncTask(String text2, Continuation continuation) {
            super(2, continuation);
            this.text = text2;
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            NebulaDashboardApiClient.StatisticsTask.AltAsyncTask altAsyncTask = new NebulaDashboardApiClient.StatisticsTask.AltAsyncTask(this.text, continuation);
            altAsyncTask.receiver = obj;
            return altAsyncTask;
         }
      }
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
      public final NebulaDashboardApiClient this$0;
      public int count;

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.count |= Integer.MIN_VALUE;
         return NebulaDashboardApiClient.executeAsync(this.this$0, this);
      }

      public AsyncContinuation(NebulaDashboardApiClient this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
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
      public Object cachedState;
      public Object result;
      public final NebulaDashboardApiClient this$0;
      public int count;

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.count |= Integer.MIN_VALUE;
         return NebulaDashboardApiClient.executeAsync(this.this$0, null, this);
      }

      public SecondaryAsyncContinuation(NebulaDashboardApiClient this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }
   }

   public static final class AltAsyncContinuation extends ContinuationImpl {
      public Object state;
      public Object secondaryState;
      public Object altState;
      public Object fallbackState;
      public Object extraState;
      public Object auxState;
      public Object extendedState;
      public Object deferredState;
      public Object pendingState;
      public Object cachedState;
      public Object result;
      public final NebulaDashboardApiClient this$0;
      public int count;

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.count |= Integer.MIN_VALUE;
         return NebulaDashboardApiClient.executeAsyncSecondary(this.this$0, null, this);
      }

      public AltAsyncContinuation(NebulaDashboardApiClient this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }
   }
}
