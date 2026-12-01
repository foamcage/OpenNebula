package zip.nebula.client.identity;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.AwaitKt;
import kotlinx.coroutines.CoroutineName;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.CoroutineStart;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.Dispatchers;
import zip.nebula.client.assets.AssetRepository;
import zip.nebula.client.model.Role;
import zip.nebula.client.nativebridge.CinewireRecorderBridge;
import zip.nebula.client.nativebridge.NativeBridge;
import zip.nebula.client.util.io.BinaryCodec;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.restoration.OfflineIdentity;
public final class IdentityService {
   public static final IdentityService INSTANCE = new IdentityService();
   public static final CoroutineScope AUTH_SCOPE = CoroutineScopeKt.CoroutineScope(
      Dispatchers.getIO().plus(CoroutineUtils.supervisorJob()).plus(new CoroutineName("Nebula startup"))
   );
   public static final Deferred USER_PROFILE_DEFERRED = KotlinReflectBridge.BuildersKt_async$default(
      AUTH_SCOPE, null, CoroutineStart.LAZY, new IdentityService.LoadSoundsCoroutine(null), 1, null
   );
   public static final Lazy SOUNDS_DEFERRED_LAZY = LazyKt.lazy(((kotlin.jvm.functions.Function0) IdentityService::preloadAlertSounds));
   public static final Deferred SESSION_TOKEN_DEFERRED = KotlinReflectBridge.BuildersKt_async$default(
      AUTH_SCOPE, null, CoroutineStart.LAZY, new IdentityService.BootstrapAuthCoroutine(null), 1, null
   );
   public static final Deferred BOOTSTRAP_DEFERRED = KotlinReflectBridge.BuildersKt_async$default(
      AUTH_SCOPE, null, CoroutineStart.LAZY, new IdentityService.FetchSessionTokenCoroutine(null), 1, null
   );

   public final void shutdownAuthScope() {
      CoroutineUtils.cancel(AUTH_SCOPE);
   }

   private final Object loadOfflineIdentity(Continuation continuation) {
      return OfflineIdentity.fromGame(continuation);
   }

   // $VF: Irreducible bytecode was duplicated to produce valid code
   private final Object verifySessionLocal(Continuation continuation) {
      IdentityService.VerifySessionContinuation verifySessionContinuation;
      label76: {
         if (continuation instanceof IdentityService.VerifySessionContinuation) {
            verifySessionContinuation = (IdentityService.VerifySessionContinuation)continuation;
            if ((verifySessionContinuation.label & -2147483648) != 0) {
               verifySessionContinuation.label -= Integer.MIN_VALUE;
               break label76;
            }
         }

         verifySessionContinuation = new IdentityService.VerifySessionContinuation(this, continuation);
      }

      Object result = verifySessionContinuation.result;
      Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
      int idx;
      int index;
      switch (verifySessionContinuation.label) {
         case 0:
            ResultKt.throwOnFailure(result);
            idx = 50;
            index = 0;
            break;
         case 1:
            boolean flag = false;
            int retryDelayMs = verifySessionContinuation.retryDelayMs;
            index = verifySessionContinuation.maxAttempts;
            idx = verifySessionContinuation.attemptIndex;
            byte[] resultAlt = (byte[])verifySessionContinuation.resultAlt;
            ResultKt.throwOnFailure(result);
            index++;
            break;
         default:
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
      }

      while (index < idx) {
         byte[] byteVals = NativeBridge.nativeGetIdentitySessionBytes();
         if (byteVals.length != 0) {
            ByteBuffer byteBuffer = ByteBuffer.wrap(byteVals).order(ByteOrder.BIG_ENDIAN);
            Role role = (Role)Role.getEntries().get(byteBuffer.getShort());
            String str = BinaryCodec.readString(byteBuffer);
            String str2 = BinaryCodec.readString(byteBuffer);
            CharSequence str3 = BinaryCodec.readString(byteBuffer);
            CharSequence str4;
            if (str3.length() == 0) {
               str4 = null;
            } else {
               str4 = str3;
            }

            String str5 = (String)str4;
            CharSequence str6 = BinaryCodec.readString(byteBuffer);
            if (str6.length() == 0) {
               str4 = null;
            } else {
               str4 = str6;
            }

            String str7 = (String)str4;
            return new UserProfile(role, str, str2, str5, str7);
         }

         long longVal = DurationKt.toDuration(100, DurationUnit.MILLISECONDS);
         verifySessionContinuation.resultAlt = SpillingKt.nullOutSpilledVariable(byteVals);
         verifySessionContinuation.attemptIndex = idx;
         verifySessionContinuation.maxAttempts = index;
         verifySessionContinuation.retryDelayMs = index;
         verifySessionContinuation.label = 1;
         if (KotlinReflectBridge.DelayKt_delay_VtjQ1oo(longVal, verifySessionContinuation) == coroutineSuspended) {
            return coroutineSuspended;
         }

         index++;
      }

      throw new IllegalStateException("User record not received".toString());
   }

   public final void startPreloadTasks() {
      USER_PROFILE_DEFERRED.start();
      this.resolveSoundsDeferred().start();
      SESSION_TOKEN_DEFERRED.start();
      BOOTSTRAP_DEFERRED.start();
   }

   public final void awaitBootstrapComplete() {
      this.awaitDeferredBlocking(BOOTSTRAP_DEFERRED);
   }

   public static final Object invokeLoadOfflineIdentity(IdentityService identityService, Continuation continuation) {
      return identityService.loadOfflineIdentity(continuation);
   }

   public static final Deferred getSoundsDeferred(IdentityService identityService) {
      return identityService.resolveSoundsDeferred();
   }

   public static final Deferred getSESSION_TOKEN_DEFERRED() {
      return SESSION_TOKEN_DEFERRED;
   }

   private final Deferred resolveSoundsDeferred() {
      Lazy lazy = SOUNDS_DEFERRED_LAZY;
      return (Deferred)lazy.getValue();
   }

   public final void awaitSessionToken() {
      this.awaitDeferredBlocking(SESSION_TOKEN_DEFERRED);
   }

   public static final Deferred getUSER_PROFILE_DEFERRED() {
      return USER_PROFILE_DEFERRED;
   }

   public final void blockUntilVerified() {
      KotlinReflectBridge.BuildersKt_runBlockingK$default(null, new IdentityService.FetchUserRecordCoroutine(null), 1, null);
   }

   public static final Deferred getBOOTSTRAP_DEFERRED() {
      return BOOTSTRAP_DEFERRED;
   }

   private final Object awaitDeferredBlocking(Deferred deferred) {
      return deferred.isCompleted()
         ? deferred.getCompleted()
         : KotlinReflectBridge.BuildersKt_runBlockingK$default(null, new IdentityService.AwaitUserProfileCoroutine(deferred, null), 1, null);
   }

   public static final Deferred preloadAlertSounds() {
      CoroutineScope scope = AUTH_SCOPE;
      String[] strs = new String[]{"scream.wav", "metal-pipe.wav", "kuudra-lego.wav"};
      return AssetRepository.INSTANCE.prefetchAssetsAsync(scope, strs);
   }

   public final UserProfile getUserProfileBlocking() {
      return (UserProfile)this.awaitDeferredBlocking(USER_PROFILE_DEFERRED);
   }

   public static final class FetchUserRecordCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         NativeBridge.getText();
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               Deferred[] deferreds = new Deferred[]{
                  IdentityService.getUSER_PROFILE_DEFERRED(),
                  IdentityService.getSoundsDeferred(IdentityService.INSTANCE),
                  IdentityService.getSESSION_TOKEN_DEFERRED(),
                  IdentityService.getBOOTSTRAP_DEFERRED()
               };
               Continuation continuation = this;
               this.label = 1;
               if (AwaitKt.awaitAll(deferreds, continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return Unit.INSTANCE;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((IdentityService.FetchUserRecordCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public FetchUserRecordCoroutine(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new IdentityService.FetchUserRecordCoroutine(continuation);
      }
   }

   public static final class AwaitUserProfileCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final Deferred deferredTask;

      public AwaitUserProfileCoroutine(Deferred deferredTask2, Continuation continuation) {
         super(2, continuation);
         this.deferredTask = deferredTask2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         NativeBridge.getText();
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Object obj2;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               obj2 = this.deferredTask;
               Continuation continuation = this;
               this.label = 1;
               obj2 = ((Deferred)obj2).await(continuation);
               if (obj2 == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               obj2 = (Deferred)obj;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return obj2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new IdentityService.AwaitUserProfileCoroutine(this.deferredTask, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((IdentityService.AwaitUserProfileCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class LoadSoundsCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         NativeBridge.getText();
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Object obj2;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               obj2 = IdentityService.INSTANCE;
               Continuation continuation = this;
               this.label = 1;
               obj2 = IdentityService.invokeLoadOfflineIdentity((IdentityService)obj2, continuation);
               if (obj2 == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               obj2 = obj;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return obj2;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((IdentityService.LoadSoundsCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public LoadSoundsCoroutine(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new IdentityService.LoadSoundsCoroutine(continuation);
      }
   }

   public static final class VerifySessionContinuation extends ContinuationImpl {
      public int attemptIndex;
      public int maxAttempts;
      public int retryDelayMs;
      public Object resultAlt;
      public Object result;
      public final IdentityService this$0;
      public int label;

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.label |= Integer.MIN_VALUE;
         return IdentityService.invokeLoadOfflineIdentity(this.this$0, this);
      }

      public VerifySessionContinuation(IdentityService this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }
   }

   public static final class FetchSessionTokenCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         NativeBridge.getText();
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               CinewireRecorderBridge cinewireRecorderBridge = CinewireRecorderBridge.INSTANCE;
               Continuation continuation = this;
               this.label = 1;
               if (cinewireRecorderBridge.computeNativeContinuationPrimary(continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return Unit.INSTANCE;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((IdentityService.FetchSessionTokenCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public FetchSessionTokenCoroutine(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new IdentityService.FetchSessionTokenCoroutine(continuation);
      }
   }

   public static final class BootstrapAuthCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         NativeBridge.getText();
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               NativePathfinderBridge nativePathfinderBridge = NativePathfinderBridge.INSTANCE;
               Continuation continuation = this;
               this.label = 1;
               if (nativePathfinderBridge.initializeEngine(continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return Unit.INSTANCE;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((IdentityService.BootstrapAuthCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public BootstrapAuthCoroutine(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new IdentityService.BootstrapAuthCoroutine(continuation);
      }
   }
}
