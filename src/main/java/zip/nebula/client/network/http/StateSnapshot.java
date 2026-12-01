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

public final class StateSnapshot {
      public final String text;
      public final Function1 handler;
      public volatile Object state;
      public long timestamp;
      public Deferred pendingTask;

      public StateSnapshot(String text2, Function1 handler2) {
         this.text = text2;
         this.handler = handler2;
      }

      public final Object getState() {
         this.resolvePendingTask();
         return this.state;
      }

      public final Object executeAsync(Continuation continuation) {
         StateSnapshot.AsyncContinuation asyncContinuation;
         label42: {
            if (continuation instanceof StateSnapshot.AsyncContinuation) {
               asyncContinuation = (StateSnapshot.AsyncContinuation)continuation;
               if ((asyncContinuation.count & -2147483648) != 0) {
                  asyncContinuation.count -= Integer.MIN_VALUE;
                  break label42;
               }
            }

            asyncContinuation = new StateSnapshot.AsyncContinuation(this, continuation);
         }

         Object result = asyncContinuation.result;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (asyncContinuation.count) {
            case 0:
               ResultKt.throwOnFailure(result);
               Deferred deferred = this.resolvePendingTask();
               if (this.state == null && deferred != null) {
                  asyncContinuation.state = SpillingKt.nullOutSpilledVariable(deferred);
                  asyncContinuation.count = 1;
                  if (deferred.await(asyncContinuation) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               }
               break;
            case 1:
               Deferred state2 = (Deferred)asyncContinuation.state;
               ResultKt.throwOnFailure(result);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return this.state;
      }

      private synchronized Deferred resolvePendingTask() {
         Deferred pendingTask2 = this.pendingTask;
         if (pendingTask2 != null) {
            Deferred deferred = pendingTask2.isActive() ? pendingTask2 : null;
            if (deferred != null) {
               return deferred;
            }
         }

         long nowMs = System.currentTimeMillis();
         if (nowMs - this.timestamp < 60000L) {
            return null;
         } else {
            this.timestamp = nowMs;
            Deferred deferred2 = CoroutineUtils.async(NebulaRuntime.getCLIENT_SCOPE(), new StateSnapshot.FailedFetchTask(this, null));
            this.pendingTask = deferred2;
            return deferred2;
         }
      }

      public static final void updateState(StateSnapshot stateSnapshot, Object obj) {
         stateSnapshot.state = obj;
      }

      public static final Function1 resolveHandler(StateSnapshot stateSnapshot) {
         return stateSnapshot.handler;
      }

      public static final String resolveText(StateSnapshot stateSnapshot) {
         return stateSnapshot.text;
      }

      public static final class AsyncContinuation extends ContinuationImpl {
         public Object state;
         public Object result;
         public final StateSnapshot this$0;
         public int count;

         public AsyncContinuation(StateSnapshot this0, Continuation continuation) {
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

      public static final class FailedFetchTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public Object state;
         public int label;
         public final StateSnapshot this$0;

         public FailedFetchTask(StateSnapshot this0, Continuation continuation) {
            super(2, continuation);
            this.this$0 = this0;
         }

         // $VF: Handled exception range with multiple entry points by splitting it
         // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
         @Override
         public final Object invokeSuspend(Object obj) {
            Object cancellationException;
            label55: {
               label42: {
                  Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                  StateSnapshot stateSnapshot;
                  switch (this.label) {
                     case 0:
                        ResultKt.throwOnFailure(obj);

                        try {
                           stateSnapshot = this.this$0;
                           Function1 callback = StateSnapshot.resolveHandler(this.this$0);
                           this.state = stateSnapshot;
                           this.label = 1;
                           cancellationException = callback.invoke(this);
                        } catch (CancellationException ex) {
                           cancellationException = ex;
                           break label55;
                        } catch (Exception ex2) {
                           cancellationException = ((ex2));
                           break label42;
                        }

                        if (cancellationException == coroutineSuspended) {
                           return coroutineSuspended;
                        }
                        break;
                     case 1:
                        stateSnapshot = (StateSnapshot)this.state;

                        try {
                           ResultKt.throwOnFailure(obj);
                           cancellationException = obj;
                           break;
                        } catch (CancellationException ex3) {
                           cancellationException = ex3;
                           break label55;
                        } catch (Exception ex4) {
                           cancellationException = ((ex4));
                           break label42;
                        }
                     default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                  }

                  try {
                     StateSnapshot.updateState(stateSnapshot, cancellationException);
                     return Unit.INSTANCE;
                  } catch (CancellationException ex5) {
                     cancellationException = ex5;
                     break label55;
                  } catch (Exception ex6) {
                     cancellationException = ((ex6));
                  }
               }

               Exception ex7 = ((CancellationException) cancellationException);
               NebulaClient.INSTANCE
                  .getLOGGER()
                  .warn("Failed to fetch " + StateSnapshot.resolveText(this.this$0) + " prices: " + ex7.getMessage());
               return Unit.INSTANCE;
            }

            CancellationException cancellationException2 = ((CancellationException) cancellationException);
            throw cancellationException2;
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new StateSnapshot.FailedFetchTask(this.this$0, continuation);
         }

         public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((StateSnapshot.FailedFetchTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
         }
      }
   }
