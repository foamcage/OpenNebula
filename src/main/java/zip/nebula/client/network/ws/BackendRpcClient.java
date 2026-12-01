package zip.nebula.client.network.ws;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.packet.SessionPackets.RpcResponsePacket;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BackendRpcClient {
   public static final BackendRpcClient INSTANCE = new BackendRpcClient();
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);
   public static final byte[] FLAG_BYTE_ARRAY = new byte[0];
   public static final AtomicInteger sequenceCounter = new AtomicInteger();
   public static final ConcurrentHashMap concurrentMap = new ConcurrentHashMap();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd65f0} ({@code Java_zip_nebula_client_lllIlllIIIIllllIllIlllIllIllllllIIlIIllIIlIIlllllIIIIlIIIlllIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIlllIIIIllllIllIlllIllIllllllIIlIIllIIlIIlllllIIIIlIIIlllIlll}
    * @jniSymbol {@code lllIllIIlIlllIIIlIIIlllIlIIllIIIlIIlIIIlIlIlIIlIlIlllllIIIlllllI}
    */
   public final native void sendRpcRequest(short shortVal, byte[] byteVals, Function2 block);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd65f0} ({@code Java_zip_nebula_client_lllIlllIIIIllllIllIlllIllIllllllIIlIIllIIlIIlllllIIIIlIIIlllIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIlllIIIIllllIllIlllIllIllllllIIlIIllIIlIIlllllIIIIlIIIlllIlll}
    * @jniSymbol {@code IIIllllIIIIlIIIlIIIllIllllIIllllIIllIllIIlllllIIllllIIIlIlIIIlIl}
    */
   public final native void handleRpcResponse(RpcResponsePacket rpcResponsePacket);

   private static final void processComposableContent(Function2 block, RpcResponsePacket rpcResponsePacket) {
      block.invoke(rpcResponsePacket.getStatusCode(), rpcResponsePacket.getPayload());
   }

   public static final long getTIMEOUT_DURATION() {
      return TIMEOUT_DURATION;
   }

   public static final ConcurrentHashMap getConcurrentMap() {
      return concurrentMap;
   }

   public static final byte[] getFLAG_BYTE_ARRAY() {
      return FLAG_BYTE_ARRAY;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfd65f0}
    * JNI Export: {@code Java_zip_nebula_client_lllIlllIIIIllllIllIlllIllIllllllIIlIIllIIlIIlllllIIIIlIIIlllIlll__00024obliqa}
    * Original Class: {@code zip/nebula/client/lllIlllIIIIllllIllIlllIllIllllllIIlIIllIIlIIlllllIIIIlIIIlllIlll}
    */
   private static native void $obliqa();

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final int count;

      public AsyncTask(int count2, Continuation continuation) {
         super(2, continuation);
         this.count = count2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               long timeout_duration = BackendRpcClient.getTIMEOUT_DURATION();
               Continuation continuation = this;
               this.label = 1;
               if (KotlinStdlib.delayDuration(timeout_duration, continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         Function2 block = (Function2)BackendRpcClient.getConcurrentMap().remove(Integer.valueOf(this.count));
         if (block != null) {
            Function2 block2 = block;
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> BackendRpcClient.AsyncTask.processComposableContent(block2)));
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new BackendRpcClient.AsyncTask(this.count, continuation);
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((BackendRpcClient.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void processComposableContent(Function2 block) {
         block.invoke((byte)5, BackendRpcClient.getFLAG_BYTE_ARRAY());
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
