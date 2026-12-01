package zip.nebula.client.ui.render.world;

import com.mojang.blaze3d.platform.NativeImage;
import io.ktor.client.HttpClient;
import io.ktor.client.call.HttpClientCall;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import io.ktor.util.reflect.TypeInfo;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CancellationException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.NonCancellable;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.TickRateManager;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.network.dto.feature.CosmeticDTO;
import zip.nebula.client.network.dto.feature.CosmeticDataDTO;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.ui.image.GifCapeAnimation;
import zip.nebula.client.ui.image.ImageDecodeDispatchers;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.render.gpu.AnimatedGifCapeTexture;
public final class CapeRuntimeManager {
   public static final CapeRuntimeManager INSTANCE = new CapeRuntimeManager();
   public static long timestamp;
   public static long primaryTimestamp;
   public static final LinkedHashSet orderedSet = new LinkedHashSet();
   public static final CapeRuntimeManager.PlayerResourceCache clientClass = new CapeRuntimeManager.PlayerResourceCache(((kotlin.jvm.functions.Function1) str -> CapeRuntimeManager.createText((java.lang.String) str)), ((kotlin.jvm.functions.Function1) (_a0) -> { CapeRuntimeManager.processCapeRuntimeManager((CapeRuntimeManager)(INSTANCE), ((zip.nebula.client.ui.render.world.CapeRuntimeManager.NamedEntry) _a0)); return kotlin.Unit.INSTANCE; }));

   public static final void processLookupMap(Map map) {
      clientClass.replaceAllBindings(map);
   }

   private void processTarget(CapeRuntimeManager.NamedEntry namedEntry) {
      namedEntry.setEnabled(true);
      Job activeJob = namedEntry.getActiveJob();
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      if (namedEntry.isPrimaryEnabled()) {
         MinecraftAccessor.getInstance().getTextureManager().release(namedEntry.getIdentifier());
      }
   }

   public final void applyCosmeticDTO(CosmeticDTO cosmeticDTO) {
      CosmeticDataDTO data = cosmeticDTO.getData();
      if (data instanceof CosmeticDataDTO.CapeData) {
         CosmeticDataDTO.CapeData capeData = (data instanceof CosmeticDataDTO.CapeData ? (CosmeticDataDTO.CapeData)data : null);
         MinecraftAccessor.getInstance().execute(((Runnable) () -> CapeRuntimeManager.processCosmeticDTO(cosmeticDTO, capeData)));
      }
   }

   public static final LinkedHashSet getOrderedSet() {
      return orderedSet;
   }

   public final void applyItems(List list) {
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         CosmeticDTO cosmeticDTO = (CosmeticDTO)item;
         CosmeticDataDTO data = cosmeticDTO.getData();
         CosmeticDataDTO.CapeData capeData = data instanceof CosmeticDataDTO.CapeData ? (CosmeticDataDTO.CapeData)data : null;
         Pair pair;
         if (data instanceof CosmeticDataDTO.CapeData) {
            CosmeticDataDTO.CapeData capeData2 = capeData;
            pair = TuplesKt.to(cosmeticDTO.getUuid(), capeData2.getCape());
         } else {
            pair = null;
         }

         if (pair != null) {
            Pair pair2 = pair;
            list2.add(pair2);
         }
      }

      Map map = MapsKt.toMap((List)list2);
      MinecraftAccessor.getInstance().execute(((Runnable) () -> CapeRuntimeManager.processLookupMap(map)));
   }

   public final void processTarget() {
      clientClass.evictAll();
   }

   public final void applyEnabled(boolean flag) {
      long val;
      boolean matched;
      label45: {
         val = System.nanoTime();
         if (flag && !MinecraftAccessor.getInstance().isPaused() && !MinecraftAccessor.getInstance().getWindow().isMinimized()) {
            label40: {
               ClientLevel level = MinecraftAccessor.getInstance().level;
               if (level != null) {
                  TickRateManager tickRateManager = level.tickRateManager();
                  if (tickRateManager != null) {
                     matched = !tickRateManager.runsNormally();
                     break label40;
                  }
               }

               matched = false;
            }

            if (!matched) {
               matched = true;
               break label45;
            }
         }

         matched = false;
      }

      boolean matched2 = matched;
      Iterable iterable = orderedSet;

      for (Object item : iterable) {
         AnimatedGifCapeTexture animatedGifCapeTexture = (AnimatedGifCapeTexture)item;
         animatedGifCapeTexture.processTimestamp(val, matched2);
      }
   }

   private void startTarget(CapeRuntimeManager.NamedEntry namedEntry) {
      namedEntry.setActiveJob(
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new CapeRuntimeManager.AsyncTask(namedEntry, null))
      );
   }

   public static final void processCapeRuntimeManager(CapeRuntimeManager capeRuntimeManager, CapeRuntimeManager.NamedEntry namedEntry) {
      capeRuntimeManager.processTarget(namedEntry);
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      clientClass.evictAll();
   }

   public static final void processCosmeticDTO(CosmeticDTO cosmeticDTO, CosmeticDataDTO.CapeData capeData) {
      clientClass.bindPlayer(cosmeticDTO.getUuid(), capeData.getCape());
   }

   public static final CapeRuntimeManager.NamedEntry createText(String str) {
      int idx = ((int)(timestamp++));
      return new CapeRuntimeManager.NamedEntry(str, NebulaRuntime.resolveNebula("cape/runtime/" + idx), System.nanoTime());
   }

   public static final boolean isTimestamp(long longVal, CapeRuntimeManager.NamedEntry namedEntry) {
      return longVal - namedEntry.getTimestamp() >= 60000000000L;
   }

   static {
      ClientEventBus.processPayloadPrimary(INSTANCE);
   }

   public final void applyUniqueId(java.util.UUID uuid) {
      MinecraftAccessor.getInstance().execute(((Runnable) () -> CapeRuntimeManager.processUniqueId(uuid)));
   }

   public static final void processUniqueId(java.util.UUID uuid) {
      clientClass.unbindPlayer(uuid);
   }

   @Subscribe
   public final void onPost(MinecraftTickEvent.Post post) {
      long nowNanos = System.nanoTime();
      if (nowNanos >= primaryTimestamp) {
         primaryTimestamp = nowNanos + 1000000000L;
         clientClass.evictMatching(((kotlin.jvm.functions.Function1) namedEntry -> CapeRuntimeManager.isTimestamp(nowNanos, (CapeRuntimeManager.NamedEntry) namedEntry)));
      }
   }

   public static final CapeRuntimeManager.PlayerResourceCache getClientClass() {
      return clientClass;
   }

   public final Identifier resolveIdentifier(java.util.UUID uuid) {
      CapeRuntimeManager.NamedEntry orLoadForPlayer = (CapeRuntimeManager.NamedEntry)clientClass.getOrLoadForPlayer(uuid);
      if (orLoadForPlayer == null) {
         return null;
      } else {
         CapeRuntimeManager.NamedEntry namedEntry = orLoadForPlayer;
         long nowNanos = System.nanoTime();
         namedEntry.setTimestamp(nowNanos);
         if (!namedEntry.isPrimaryEnabled() && namedEntry.getActiveJob() == null && nowNanos >= namedEntry.getPrimaryTimestamp()) {
            this.startTarget(namedEntry);
         }

         Identifier identifier = namedEntry.getIdentifier();
         return namedEntry.isPrimaryEnabled() ? identifier : null;
      }
   }

   public static final class NamedEntry {
      public final String text;
      public final Identifier identifier;
      public volatile long timestamp;
      public volatile boolean enabled;
      public Job activeJob;
      public boolean primaryEnabled;
      public long primaryTimestamp;

      public final void setActiveJob(Job activeJob2) {
         this.activeJob = activeJob2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final void setPrimaryEnabled(boolean primaryEnabled2) {
         this.primaryEnabled = primaryEnabled2;
      }

      public final String getText() {
         return this.text;
      }

      public final boolean isState() {
         return !this.enabled && System.nanoTime() - this.timestamp < 250000000L;
      }

      public final void setTimestamp(long timestamp2) {
         this.timestamp = timestamp2;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public final boolean isPrimaryEnabled() {
         return this.primaryEnabled;
      }

      public final Identifier getIdentifier() {
         return this.identifier;
      }

      public final Job getActiveJob() {
         return this.activeJob;
      }

      public NamedEntry(String text2, Identifier identifier2, long timestamp2) {
         this.text = text2;
         this.identifier = identifier2;
         this.timestamp = timestamp2;
      }

      public final void setPrimaryTimestamp(long primaryTimestamp2) {
         this.primaryTimestamp = primaryTimestamp2;
      }

      public final long getPrimaryTimestamp() {
         return this.primaryTimestamp;
      }
   }


   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object payload;
      public Object primaryPayload;
      public int count;
      public final CapeRuntimeManager.NamedEntry nestedState;

      public AsyncTask(CapeRuntimeManager.NamedEntry nestedState2, Continuation continuation) {
         super(2, continuation);
         this.nestedState = nestedState2;
      }

      @Override
      public final Object invokeSuspend(Object param1) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         ObjectRef decodedRef;
         Throwable pendingFailure = null;
         int phase;

         switch (this.count) {
            case 0:
               ResultKt.throwOnFailure(param1);
               decodedRef = new ObjectRef();
               phase = 0;
               break;
            case 1:
               decodedRef = (ObjectRef)this.payload;
               phase = 1;
               break;
            case 2:
               decodedRef = (ObjectRef)this.payload;
               phase = 2;
               break;
            case 3:
               decodedRef = (ObjectRef)this.payload;
               phase = 3;
               break;
            case 4:
               decodedRef = (ObjectRef)this.payload;
               ResultKt.throwOnFailure(param1);
               phase = 5;
               break;
            case 5:
            case 8:
               ResultKt.throwOnFailure(param1);
               return Unit.INSTANCE;
            case 6:
               decodedRef = (ObjectRef)this.payload;
               ResultKt.throwOnFailure(param1);
               phase = 7;
               break;
            case 7:
               decodedRef = (ObjectRef)this.payload;
               ResultKt.throwOnFailure(param1);
               phase = 8;
               break;
            case 9:
               pendingFailure = (Throwable)this.primaryPayload;
               decodedRef = (ObjectRef)this.payload;
               ResultKt.throwOnFailure(param1);
               phase = 10;
               break;
            case 10:
               pendingFailure = (Throwable)this.primaryPayload;
               ResultKt.throwOnFailure(param1);
               throw KotlinResultUtils.sneakyThrow(pendingFailure);
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         if (phase <= 3) {
            try {
               if (phase <= 1) {
                  try {
                     if (phase == 0) {
                        this.payload = decodedRef;
                        this.count = 1;
                        if (resolveNamedEntry(this.nestedState, decodedRef, this.nestedState.getText(), this) == coroutineSuspended) {
                           return coroutineSuspended;
                        }
                     } else {
                        ResultKt.throwOnFailure(param1);
                     }
                     phase = 3;
                  } catch (CancellationException ex) {
                     throw ex;
                  } catch (Exception ex) {
                     NebulaClient.INSTANCE.getLOGGER().warn("Failed to load cape; trying error texture", ex);
                     if (this.nestedState.isState()) {
                        this.payload = decodedRef;
                        this.primaryPayload = null;
                        this.count = 2;
                        if (resolveNamedEntry(this.nestedState, decodedRef, "https://cdn.nebulaclient.net/public/ERROR_CAPE.png", this) == coroutineSuspended) {
                           return coroutineSuspended;
                        }
                     }
                     phase = 3;
                  }
               } else if (phase == 2) {
                  ResultKt.throwOnFailure(param1);
                  phase = 3;
               }

               if (phase == 3) {
                  if (this.count == 3) {
                     ResultKt.throwOnFailure(param1);
                  } else {
                     this.payload = decodedRef;
                     this.primaryPayload = null;
                     this.count = 3;
                     if (BuildersKt.withContext(
                           AnimatedGifCapeTexture.MinecraftMainDispatcher.getNestedState(),
                           new CapeRuntimeManager.AsyncTask.NebulaCapeTask(decodedRef, this.nestedState, null),
                           this
                        )
                        == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                  }
                  phase = 4;
               }
            } catch (CancellationException ex) {
               pendingFailure = ex;
               phase = 9;
            } catch (Exception ex) {
               NebulaClient.INSTANCE.getLOGGER().error("Failed to prepare cape texture", ex);
               this.payload = decodedRef;
               this.primaryPayload = null;
               this.count = 6;
               if (BuildersKt.withContext(
                     NonCancellable.INSTANCE.plus(AnimatedGifCapeTexture.MinecraftMainDispatcher.getNestedState()),
                     new CapeRuntimeManager.AsyncTask.AsyncTaskEntry(this.nestedState, null),
                     this
                  )
                  == coroutineSuspended) {
                  return coroutineSuspended;
               }
               phase = 7;
            } catch (Throwable t) {
               pendingFailure = t;
               phase = 9;
            }
         }

         if (phase == 4 || phase == 7) {
            int nextLabel = phase == 4 ? 4 : 7;
            this.payload = decodedRef;
            this.primaryPayload = null;
            this.count = nextLabel;
            if (BuildersKt.withContext(
                  NonCancellable.INSTANCE.plus(ImageDecodeDispatchers.INSTANCE.getDispatcher()),
                  new CapeRuntimeManager.AsyncTask.PrimaryAsyncTaskEntry(decodedRef, null),
                  this
               )
               == coroutineSuspended) {
               return coroutineSuspended;
            }
            phase = phase == 4 ? 5 : 8;
         }

         if (phase == 5 || phase == 8) {
            this.payload = null;
            this.primaryPayload = null;
            this.count = phase;
            if (BuildersKt.withContext(
                  NonCancellable.INSTANCE.plus(AnimatedGifCapeTexture.MinecraftMainDispatcher.getNestedState()),
                  new CapeRuntimeManager.AsyncTask.SecondaryAsyncTaskEntry(this.nestedState, null),
                  this
               )
               == coroutineSuspended) {
               return coroutineSuspended;
            }
            return Unit.INSTANCE;
         }

         if (phase == 9) {
            this.payload = decodedRef;
            this.primaryPayload = pendingFailure;
            this.count = 9;
            if (BuildersKt.withContext(
                  NonCancellable.INSTANCE.plus(ImageDecodeDispatchers.INSTANCE.getDispatcher()),
                  new CapeRuntimeManager.AsyncTask.PrimaryAsyncTaskEntry(decodedRef, null),
                  this
               )
               == coroutineSuspended) {
               return coroutineSuspended;
            }
            phase = 10;
         }

         if (phase == 10) {
            this.payload = null;
            this.primaryPayload = pendingFailure;
            this.count = 10;
            if (BuildersKt.withContext(
                  NonCancellable.INSTANCE.plus(AnimatedGifCapeTexture.MinecraftMainDispatcher.getNestedState()),
                  new CapeRuntimeManager.AsyncTask.SecondaryAsyncTaskEntry(this.nestedState, null),
                  this
               )
               == coroutineSuspended) {
               return coroutineSuspended;
            }
            throw KotlinResultUtils.sneakyThrow(pendingFailure);
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new CapeRuntimeManager.AsyncTask(this.nestedState, continuation);
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((CapeRuntimeManager.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      private static final Object resolveNamedEntry(CapeRuntimeManager.NamedEntry namedEntry, ObjectRef objectRef, String str, Continuation continuation) {
         CapeRuntimeManager.AsyncTask.SuspendContinuation suspendContinuation;
         label59: {
            if (continuation instanceof CapeRuntimeManager.AsyncTask.SuspendContinuation) {
               suspendContinuation = (CapeRuntimeManager.AsyncTask.SuspendContinuation)continuation;
               if ((suspendContinuation.count & -2147483648) != 0) {
                  suspendContinuation.count -= Integer.MIN_VALUE;
                  break label59;
               }
            }

            suspendContinuation = new CapeRuntimeManager.AsyncTask.SuspendContinuation(continuation);
         }

         Object obj;
         Object httpStatement;
         label63: {
            Object result = suspendContinuation.result;
            obj = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (suspendContinuation.count) {
               case 0:
                  ResultKt.throwOnFailure(result);
                  HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
                  boolean flag = false;
                  boolean matched = false;
                  HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
                  boolean matched2 = false;
                  HttpRequestKt.url(httpRequestBuilder, str);
                  boolean matched3 = false;
                  boolean matched4 = false;
                  httpRequestBuilder.setMethod(HttpMethod.Get);
                  boolean matched5 = false;
                  httpStatement = new HttpStatement(httpRequestBuilder, http_client);
                  suspendContinuation.payload = namedEntry;
                  suspendContinuation.primaryPayload = objectRef;
                  suspendContinuation.secondaryPayload = SpillingKt.nullOutSpilledVariable(str);
                  suspendContinuation.alternatePayload = SpillingKt.nullOutSpilledVariable(http_client);
                  suspendContinuation.fallbackPayload = SpillingKt.nullOutSpilledVariable(str);
                  suspendContinuation.extendedPayload = SpillingKt.nullOutSpilledVariable(http_client);
                  suspendContinuation.internalPayload = SpillingKt.nullOutSpilledVariable(http_client);
                  suspendContinuation.directPayload = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                  suspendContinuation.cachedPayload = SpillingKt.nullOutSpilledVariable(http_client);
                  suspendContinuation.resolvedPayload = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                  suspendContinuation.count = 1;
                  httpStatement = ((((HttpStatement) httpStatement).execute(suspendContinuation)));
                  if (httpStatement == obj) {
                     return obj;
                  }
                  break;
               case 1:
                  boolean matched6 = false;
                  boolean matched7 = false;
                  boolean matched8 = false;
                  boolean matched9 = false;
                  HttpRequestBuilder resolvedPayload = (HttpRequestBuilder)suspendContinuation.resolvedPayload;
                  HttpClient cachedPayload = (HttpClient)suspendContinuation.cachedPayload;
                  HttpRequestBuilder directPayload = (HttpRequestBuilder)suspendContinuation.directPayload;
                  HttpClient internalPayload = (HttpClient)suspendContinuation.internalPayload;
                  HttpClient extendedPayload = (HttpClient)suspendContinuation.extendedPayload;
                  String fallbackPayload = (String)suspendContinuation.fallbackPayload;
                  HttpClient alternatePayload = (HttpClient)suspendContinuation.alternatePayload;
                  str = (String)suspendContinuation.secondaryPayload;
                  objectRef = (ObjectRef)suspendContinuation.primaryPayload;
                  namedEntry = (CapeRuntimeManager.NamedEntry)suspendContinuation.payload;
                  ResultKt.throwOnFailure(result);
                  httpStatement = ((result));
                  break;
               case 2:
                  boolean matched10 = false;
                  HttpResponse alternatePayload2 = (HttpResponse)suspendContinuation.alternatePayload;
                  str = (String)suspendContinuation.secondaryPayload;
                  objectRef = (ObjectRef)suspendContinuation.primaryPayload;
                  namedEntry = (CapeRuntimeManager.NamedEntry)suspendContinuation.payload;
                  ResultKt.throwOnFailure(result);
                  httpStatement = result;
                  break label63;
               case 3:
                  byte[] alternatePayload3 = (byte[])suspendContinuation.alternatePayload;
                  str = (String)suspendContinuation.secondaryPayload;
                  objectRef = (ObjectRef)suspendContinuation.primaryPayload;
                  namedEntry = (CapeRuntimeManager.NamedEntry)suspendContinuation.payload;
                  ResultKt.throwOnFailure(result);
                  return Unit.INSTANCE;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            Object httpResponse = (httpStatement);
            HttpClientCall call = ((HttpResponse) httpResponse).getCall();
            KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(byte[].class);
            KClass kClass = orCreateKotlinClass;

            KType kType;
            try {
               kType = Reflection.typeOf(byte[].class);
            } catch (Throwable throwable) {
               kType = null;
            }

            TypeInfo typeInfo = new TypeInfo(kClass, false, kType);
            suspendContinuation.payload = namedEntry;
            suspendContinuation.primaryPayload = objectRef;
            suspendContinuation.secondaryPayload = SpillingKt.nullOutSpilledVariable(str);
            suspendContinuation.alternatePayload = SpillingKt.nullOutSpilledVariable(httpResponse);
            suspendContinuation.fallbackPayload = null;
            suspendContinuation.extendedPayload = null;
            suspendContinuation.internalPayload = null;
            suspendContinuation.directPayload = null;
            suspendContinuation.cachedPayload = null;
            suspendContinuation.resolvedPayload = null;
            suspendContinuation.count = 2;
            httpStatement = call.bodyNullable(typeInfo, suspendContinuation);
            if (httpStatement == obj) {
               return obj;
            }
         }

         if (httpStatement == null) {
            throw new NullPointerException("null cannot be cast to non-null type kotlin.ByteArray");
         } else {
            Object byteVals = (httpStatement);
            CoroutineContext dispatcher = ImageDecodeDispatchers.INSTANCE.getDispatcher();
            Function2 alternateAsyncTaskEntry = new CapeRuntimeManager.AsyncTask.AlternateAsyncTaskEntry(namedEntry, objectRef, ((byte[]) byteVals), null);
            suspendContinuation.payload = SpillingKt.nullOutSpilledVariable(namedEntry);
            suspendContinuation.primaryPayload = SpillingKt.nullOutSpilledVariable(objectRef);
            suspendContinuation.secondaryPayload = SpillingKt.nullOutSpilledVariable(str);
            suspendContinuation.alternatePayload = SpillingKt.nullOutSpilledVariable(byteVals);
            suspendContinuation.count = 3;
            return BuildersKt.withContext(dispatcher, alternateAsyncTaskEntry, suspendContinuation) == obj ? obj : Unit.INSTANCE;
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }

      public static final Object resolveNamedEntryPrimary(CapeRuntimeManager.NamedEntry namedEntry, ObjectRef objectRef, String str, Continuation continuation) {
         return resolveNamedEntry(namedEntry, objectRef, str, continuation);
      }

      public static final class AsyncTaskEntry extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public final CapeRuntimeManager.NamedEntry nestedState;

         public AsyncTaskEntry(CapeRuntimeManager.NamedEntry nestedState2, Continuation continuation) {
            super(2, continuation);
            this.nestedState = nestedState2;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  this.nestedState.setPrimaryTimestamp(System.nanoTime() + 60000000000L);
                  return Unit.INSTANCE;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new CapeRuntimeManager.AsyncTask.AsyncTaskEntry(this.nestedState, continuation);
         }

         public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((CapeRuntimeManager.AsyncTask.AsyncTaskEntry)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
         }
      }

      public static final class NebulaCapeTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public final ObjectRef objectRef;
         public final CapeRuntimeManager.NamedEntry nestedState;

         public NebulaCapeTask(ObjectRef objectRef2, CapeRuntimeManager.NamedEntry nestedState2, Continuation continuation) {
            super(2, continuation);
            this.objectRef = objectRef2;
            this.nestedState = nestedState2;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  GifCapeAnimation element = (GifCapeAnimation)this.objectRef.element;
                  if ((GifCapeAnimation)this.objectRef.element == null) {
                     return Unit.INSTANCE;
                  } else {
                     GifCapeAnimation gifCapeAnimation = element;
                     if (CapeRuntimeManager.getClientClass().isCurrentInstance(this.nestedState.getText(), this.nestedState) && this.nestedState.isState()) {
                        NativeImage nativeImage = gifCapeAnimation.getNativeImage();

                        AbstractTexture abstractTexture;
                        try {
                           abstractTexture = gifCapeAnimation.isEnabled()
                              ? new AnimatedGifCapeTexture(
                                 this.nestedState.getIdentifier(),
                                 nativeImage,
                                 gifCapeAnimation,
                                 ((kotlin.jvm.functions.Function0) () -> ((CapeRuntimeManager.NamedEntry)(this.nestedState)).isState()),
                                 ((kotlin.jvm.functions.Function1) animatedGifCapeTexture -> CapeRuntimeManager.AsyncTask.NebulaCapeTask.resolveAnimatedGifCapeTexture((AnimatedGifCapeTexture) animatedGifCapeTexture))
                              )
                              : new DynamicTexture(((java.util.function.Supplier) () -> CapeRuntimeManager.AsyncTask.NebulaCapeTask.resolveNebulaCape(this.nestedState)), nativeImage);
                        } catch (Throwable throwable) {
                           nativeImage.close();
                           throw throwable;
                        }

                        AbstractTexture abstractTexture2 = abstractTexture;

                        try {
                           MinecraftAccessor.getInstance().getTextureManager().register(this.nestedState.getIdentifier(), abstractTexture2);
                           this.nestedState.setPrimaryEnabled(true);
                           if (abstractTexture2 instanceof AnimatedGifCapeTexture) {
                              CapeRuntimeManager.getOrderedSet().add(abstractTexture2);
                              this.objectRef.element = null;
                           }
                        } catch (Throwable throwable2) {
                           abstractTexture.close();
                           throw throwable2;
                        }

                        return Unit.INSTANCE;
                     }

                     return Unit.INSTANCE;
                  }
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new CapeRuntimeManager.AsyncTask.NebulaCapeTask(this.objectRef, this.nestedState, continuation);
         }

         public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((CapeRuntimeManager.AsyncTask.NebulaCapeTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         public static final Unit resolveAnimatedGifCapeTexture(AnimatedGifCapeTexture animatedGifCapeTexture) {
            CapeRuntimeManager.getOrderedSet().remove(animatedGifCapeTexture);
            return Unit.INSTANCE;
         }

         public static final String resolveNebulaCape(CapeRuntimeManager.NamedEntry namedEntry) {
            return "Nebula cape " + namedEntry.getIdentifier();
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
         }

      }

      public static final class SuspendContinuation extends ContinuationImpl {
         public Object payload;
         public Object primaryPayload;
         public Object secondaryPayload;
         public Object alternatePayload;
         public Object fallbackPayload;
         public Object extendedPayload;
         public Object internalPayload;
         public Object directPayload;
         public Object cachedPayload;
         public Object resolvedPayload;
         public Object result;
         public int count;

         public SuspendContinuation(Continuation continuation) {
            super(continuation);
         }

         @Override
         public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return CapeRuntimeManager.AsyncTask.resolveNamedEntryPrimary(null, null, null, this);
         }
      }

      public static final class PrimaryAsyncTaskEntry extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public final ObjectRef objectRef;

         public PrimaryAsyncTaskEntry(ObjectRef objectRef2, Continuation continuation) {
            super(2, continuation);
            this.objectRef = objectRef2;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  GifCapeAnimation element = (GifCapeAnimation)this.objectRef.element;
                  Unit unit;
                  if ((GifCapeAnimation)this.objectRef.element != null) {
                     element.close();
                     unit = Unit.INSTANCE;
                  } else {
                     unit = null;
                  }

                  return unit;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new CapeRuntimeManager.AsyncTask.PrimaryAsyncTaskEntry(this.objectRef, continuation);
         }

         public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((CapeRuntimeManager.AsyncTask.PrimaryAsyncTaskEntry)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
         }
      }

      public static final class SecondaryAsyncTaskEntry extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public final CapeRuntimeManager.NamedEntry nestedState;

         public SecondaryAsyncTaskEntry(CapeRuntimeManager.NamedEntry nestedState2, Continuation continuation) {
            super(2, continuation);
            this.nestedState = nestedState2;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  this.nestedState.setActiveJob(null);
                  return Unit.INSTANCE;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new CapeRuntimeManager.AsyncTask.SecondaryAsyncTaskEntry(this.nestedState, continuation);
         }

         public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((CapeRuntimeManager.AsyncTask.SecondaryAsyncTaskEntry)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
         }
      }

      public static final class AlternateAsyncTaskEntry extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public Object receiver;
         public final CapeRuntimeManager.NamedEntry nestedState;
         public final ObjectRef objectRef;
         public final byte[] flagByteArray;

         public AlternateAsyncTaskEntry(CapeRuntimeManager.NamedEntry nestedState2, ObjectRef objectRef2, byte[] flagByteArray2, Continuation continuation) {
            super(2, continuation);
            this.nestedState = nestedState2;
            this.objectRef = objectRef2;
            this.flagByteArray = flagByteArray2;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            CoroutineScope receiver2 = (CoroutineScope)this.receiver;
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  CoroutineScopeKt.ensureActive(receiver2);
                  if (this.nestedState.isState()) {
                     this.objectRef.element = GifCapeAnimation.COMPANION.resolveGIFCapeAnimationIsClosed(this.flagByteArray);
                  }

                  return Unit.INSTANCE;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            CapeRuntimeManager.AsyncTask.AlternateAsyncTaskEntry alternateAsyncTaskEntry = new CapeRuntimeManager.AsyncTask.AlternateAsyncTaskEntry(this.nestedState, this.objectRef, this.flagByteArray, continuation);
            alternateAsyncTaskEntry.receiver = obj;
            return alternateAsyncTaskEntry;
         }

         public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((CapeRuntimeManager.AsyncTask.AlternateAsyncTaskEntry)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
         }
      }
   }

   public final static class PlayerResourceCache {
      public final Function1 loader;
      public final Function1 disposer;
      public final HashMap playerKeyMap;
      public final HashMap resourceCache;

      public static final boolean alwaysMatch(Object obj) {
         return true;
      }

      public final void unbindPlayer(java.util.UUID uuid) {
         this.playerKeyMap.remove(uuid);
         this.evictUnreferenced();
      }

      public final void bindPlayer(java.util.UUID uuid, String str) {
         this.playerKeyMap.put(uuid, str);
         this.evictUnreferenced();
      }

      public final Object getOrLoadForPlayer(java.util.UUID uuid) {
         String str = (String)this.playerKeyMap.get(uuid);
         if (str != null) {
            String text2 = str;
            Map resourceCache2 = this.resourceCache;
            Object obj = resourceCache2.get(text2);
            if (obj == null) {
               Object item = this.loader.invoke(text2);
               resourceCache2.put(text2, item);
               str = (String)item;
            } else {
               str = (String)obj;
            }
         } else {
            str = null;
         }

         return str;
      }

      private void evictUnreferenced() {
         HashSet set = CollectionsKt.toHashSet(this.playerKeyMap.values());
         Iterator it = this.resourceCache.entrySet().iterator();

         while (it.hasNext()) {
            Entry entry = (Entry)it.next();
            String key = (String)entry.getKey();
            Object value = entry.getValue();
            if (!set.contains(key)) {
               it.remove();
               this.disposer.invoke(value);
            }
         }
      }

      public final void replaceAllBindings(Map map) {
         this.playerKeyMap.clear();
         this.playerKeyMap.putAll(map);
         this.evictUnreferenced();
      }

      public final void evictMatching(Function1 callback) {
         Iterator it = this.resourceCache.values().iterator();

         while (it.hasNext()) {
            Object obj = it.next();
            if ((Boolean)callback.invoke(obj)) {
               it.remove();
               this.disposer.invoke(obj);
            }
         }
      }

      public PlayerResourceCache(Function1 loader2, Function1 disposer2) {
         this.loader = loader2;
         this.disposer = disposer2;
         this.playerKeyMap = new HashMap();
         this.resourceCache = new HashMap();
      }

      public final void evictAll() {
         this.evictMatching(((kotlin.jvm.functions.Function1) CapeRuntimeManager.PlayerResourceCache::alwaysMatch));
      }

      public final boolean isCurrentInstance(String str, Object obj) {
         return this.resourceCache.get(str) == obj;
      }
   }
}
