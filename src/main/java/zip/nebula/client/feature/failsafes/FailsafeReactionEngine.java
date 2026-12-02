package zip.nebula.client.feature.failsafes;

import java.util.Map;
import java.util.concurrent.CancellationException;
import kotlin.ExceptionsKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.random.Random;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CompletableDeferredKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineStart;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.DelayKt;
import kotlinx.coroutines.ExecutorsKt;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.JobKt;
import kotlinx.coroutines.TimeoutKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.FailsafeEvents.PlayerDeathFailsafeEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.network.packet.TelemetryPackets.SessionTelemetryPayload;
import zip.nebula.client.network.ws.BackendRpcClient;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.detector.FailsafeRotationGuard;
public final class FailsafeReactionEngine {
   public static final FailsafeReactionEngine INSTANCE;
   public static final long timestamp;
   public static volatile boolean active;
   public static Job activeJob;
   public static Job secondaryActiveJob;
   public static Function0 callback;
   public static boolean secondaryActive;
   public static long secondaryTimestamp;
   public static int count;
   public static int secondaryCount;

   public static final void setSecondaryCount(int idx) {
      secondaryCount = idx;
   }

   public final boolean isActive() {
      return active && !FailsafeReactionPlayer.INSTANCE.isActive();
   }

   public static final void setSecondaryActive(boolean flag) {
      secondaryActive = flag;
   }

   private void updateCriticalReactions() {
      NebulaChatLogger.processTextPrimary("Critical reactions component failed");
      if (FailsafeReactionPlayer.INSTANCE.isActive()) {
         FailsafeReactionPlayer.INSTANCE.setState(false);
      }

      RotationController.INSTANCE.stopTask();
      active = false;
      secondaryActive = false;
      applyWithDefaults(this, FailsafeAlertEvent.Severity.Major, null, 2, null);
   }

   public static final void updateFailsafeReaction(FailsafeReactionEngine failsafeReactionEngine) {
      failsafeReactionEngine.updateReactionEngine();
   }

   @Subscribe
   public final void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) {
      NebulaRuntime.processCompletionCallbackSecondary(() -> FailsafeReactionEngine.updateActive(failsafeAlertEvent));
   }

   public static final void setCount(int idx) {
      count = idx;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateReactionEngine();
   }

   public static final int getCount() {
      return count;
   }

   @Subscribe
   public final void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == MacroInterruptType.REACTION) {
         this.updateReactionEngine();
      }
   }

   private void updateReactionEngine() {
      RotationController.INSTANCE.processTargetFallback();
      if (FailsafeReactionPlayer.INSTANCE.isActive()) {
         FailsafeReactionPlayer.INSTANCE.setState(false);
      }

      active = false;
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      if (secondaryActiveJob != null) {
         KotlinStdlib.cancelJob(secondaryActiveJob, null, 1);
      }

      activeJob = null;
      secondaryActiveJob = null;
      callback = null;
      secondaryActive = false;
      secondaryTimestamp = 0L;
      count = 0;
      secondaryCount = -1;
      HotbarSlotStack.INSTANCE.setENABLED(false);
   }

   private static final void updateActive(FailsafeAlertEvent failsafeAlertEvent) {
      if (!failsafeAlertEvent.isCancelled()) {
         if (!active && !FailsafeReactionPlayer.INSTANCE.isActive() && MacroLifecycleManager.INSTANCE.getActiveMacro() != null) {
            if (failsafeAlertEvent.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
               Deferred deferred = INSTANCE.launchReactionAsync(failsafeAlertEvent.getReason(), failsafeAlertEvent.getSeverity(), false);
               if (activeJob != null) {
                  KotlinStdlib.cancelJob(activeJob, null, 1);
               }

               active = true;
               RotationController.INSTANCE.processTargetPrimary();
               MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
               if (activeMacro != null) {
                  activeMacro.pause(MacroInterruptType.REACTION);
               }

               if (MacroLifecycleManager.INSTANCE.getActiveMacro() != null) {
                  FireVeilController.INSTANCE.stopIfRunning();
                  PathfindingEngine.INSTANCE.updatePathfindingEngineSafe();
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  RouteExecutor.INSTANCE.stopTask();
                  RotationController.INSTANCE.stopTask();
                  FailsafeRotationGuard.INSTANCE.updateSecondaryRotation();
                  HotbarSlotStack.INSTANCE.setENABLED(true);
                  activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), ExecutorsKt.from(MinecraftAccessor.getInstance()), new FailsafeReactionEngine.InitialRotationTask(failsafeAlertEvent, deferred, null));
               }
            }
         }
      }
   }

   public static void applyWithDefaults(FailsafeReactionEngine failsafeReactionEngine, FailsafeAlertEvent.Severity severity, Rotation rotation, int idx, Object obj) {
      if ((idx & 2) != 0) {
         rotation = null;
      }

      failsafeReactionEngine.startReactionPlayback(severity, rotation);
   }

   private final void startReactionPlayback(FailsafeAlertEvent.Severity severity, Rotation rotation) {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() == null || secondaryActive) {
         return;
      }

      if (secondaryActiveJob != null) {
         KotlinStdlib.cancelJob(secondaryActiveJob, null, 1);
      }

      if (rotation != null) {
         NebulaChatLogger.processTextSecondary("Restoring rotation: Yaw: " + rotation.getYaw() + ", Pitch: " + rotation.getPitch());
         RotationController.INSTANCE.processTargetPrimary(
            rotation, new RotationSettings(0.0, false, false, null, null, null, null, 127, null)
         );
      }

      if (0 <= secondaryCount && secondaryCount < 9) {
         NebulaChatLogger.processTextSecondary("Restoring item slot: " + secondaryCount);
         HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, secondaryCount, false, null, 6, null);
         secondaryCount = -1;
      }

      secondaryActiveJob = CoroutineUtils.launch(
         NebulaRuntime.getCLIENT_SCOPE(),
         ExecutorsKt.from(MinecraftAccessor.getInstance()),
         CoroutineStart.LAZY,
         new FailsafeReactionEngine.ResumingMacroTask(severity, null)
      );
      if (secondaryActiveJob != null) {
         secondaryActiveJob.start();
      }
   }

   public static final void updateFailsafeReactionSecondary(FailsafeReactionEngine failsafeReactionEngine) {
      failsafeReactionEngine.updateCriticalReactions();
   }

   @Subscribe
   public final void onPlayerDeathFailsafeEvent(PlayerDeathFailsafeEvent playerDeathFailsafeEvent) {
      if (active || FailsafeReactionPlayer.INSTANCE.isActive()) {
         this.updateReactionEngine();
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            activeMacro.unpause(MacroInterruptType.REACTION);
         }

         NebulaChatLogger.processTextSecondary("Resuming macro after death...");
      }
   }

   public static final Job getSecondaryActiveJob() {
      return secondaryActiveJob;
   }

   public final boolean isReactionPathSafe(Rotation rotation, Vec3 vec) {
      if (this.isActive()) {
         return true;
      }

      if (!FailsafeReactionPlayer.INSTANCE.isActive() && secondaryActiveJob == null && !secondaryActive) {
         return false;
      }

      Rotation currentRot = Rotation.COMPANION.getRotationSecondary();
      Rotation diff = rotation.resolveRotationSecondary(currentRot);
      NebulaChatLogger.processTextSecondary(
         "Received rotation packet: Yaw: "
            + rotation.getYaw()
            + ", Pitch: "
            + rotation.getPitch()
            + ", Diff: "
            + diff.getYaw()
            + ", "
            + diff.getPitch()
      );
      float distance = currentRot.computeDistance(rotation);
      if (distance < 7.0F) {
         NebulaChatLogger.processTextSecondary(
            "Ignoring insignificant rotation packet, Pos: "
               + NebulaRuntime.resolveTextEntry(vec)
               + ", Yaw: "
               + rotation.getYaw()
               + ", Pitch: "
               + rotation.getPitch()
               + ", Distance: "
               + distance
         );
         return false;
      }

      if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getPlayer().position().distanceTo(vec) > 4.0) {
         return false;
      }

      if (FailsafeReactionPlayer.INSTANCE.isActive()) {
         FailsafeReactionPlayer.INSTANCE.setFactor(FailsafeReactionPlayer.INSTANCE.getFactor() - diff.getYaw());
         FailsafeReactionPlayer.INSTANCE.setSecondaryFactor(FailsafeReactionPlayer.INSTANCE.getSecondaryFactor() - diff.getPitch());
         FailsafeReactionPlayer.INSTANCE.getCooldownTimer().reset();
      }

      if (count < 2 && !secondaryActive && java.lang.System.currentTimeMillis() - secondaryTimestamp >= 500L) {
         secondaryTimestamp = java.lang.System.currentTimeMillis();
         secondaryActive = true;
         if (secondaryActiveJob != null) {
            KotlinStdlib.cancelJob(secondaryActiveJob, null, 1);
            secondaryActiveJob = null;
         }

         CoroutineUtils.launch(
            NebulaRuntime.getCLIENT_SCOPE(),
            ExecutorsKt.from(MinecraftAccessor.getInstance()),
            new FailsafeReactionEngine.VineflowerDecompilationTask(currentRot, null)
         );
      }

      return true;
   }

   private final Object awaitReactionCompletion(Deferred deferred, Continuation continuation) {
      FailsafeReactionEngine.AsyncContinuation cont;
      if (continuation instanceof FailsafeReactionEngine.AsyncContinuation) {
         cont = (FailsafeReactionEngine.AsyncContinuation)continuation;
         if ((cont.count & Integer.MIN_VALUE) != 0) {
            cont.count -= Integer.MIN_VALUE;
         } else {
            cont = new FailsafeReactionEngine.AsyncContinuation(this, continuation);
         }
      } else {
         cont = new FailsafeReactionEngine.AsyncContinuation(this, continuation);
      }

      Object result = cont.result;
      Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
      switch (cont.count) {
         case 0:
            ResultKt.throwOnFailure(result);
            FailsafeReactionEngine.AsyncTask task = new FailsafeReactionEngine.AsyncTask(deferred, null);
            cont.state = SpillingKt.nullOutSpilledVariable(deferred);
            cont.count = 1;
            result = TimeoutKt.withTimeoutOrNull(NebulaRuntime.resolveTimestamp(timestamp), task, cont);
            if (result == coroutineSuspended) {
               return coroutineSuspended;
            }
            break;
         case 1:
            ResultKt.throwOnFailure(result);
            break;
         default:
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
      }

      try {
         if (result instanceof kotlin.Result) {
            Object unboxed = KotlinReflectBridge.Result_unbox_impl((kotlin.Result)result);
            Throwable ex = KotlinReflectBridge.Result_exceptionOrNull_impl(unboxed);
            if (ex == null) {
               FailsafeReactionDecoder.Recording recording = (FailsafeReactionDecoder.Recording)unboxed;
               RotationController.INSTANCE.processTargetFallback();
               if (FailsafeReactionPlayer.INSTANCE.playReactionFrames(recording, callback)) {
                  return Boolean.TRUE;
               }
            } else {
               String msg = ex.getMessage();
               if (msg == null) {
                  msg = "An unknown error occurred! Restart the client and try again.";
               }
               NebulaChatLogger.processTextPrimary(msg);
            }
         } else {
            NebulaChatLogger.processTextPrimary("An unknown error occurred! Restart the client and try again.");
         }
      } finally {
         if (JobKt.isActive(cont.getContext())) {
            active = false;
         }
      }

      JobKt.ensureActive(cont.getContext());
      this.updateCriticalReactions();
      return Boolean.FALSE;
   }


   static {
      INSTANCE = new FailsafeReactionEngine();
      timestamp = DurationKt.toDuration(700, DurationUnit.MILLISECONDS);
      secondaryCount = -1;
   }

public static final Deferred resolvePendingTask(FailsafeReactionEngine failsafeReactionEngine, String str, FailsafeAlertEvent.Severity severity, boolean flag) {
      return failsafeReactionEngine.launchReactionAsync(str, severity, flag);
   }

   public static final void updateFailsafeReaction(FailsafeReactionEngine failsafeReactionEngine, FailsafeAlertEvent.Severity severity, Rotation rotation) {
      failsafeReactionEngine.startReactionPlayback(severity, rotation);
   }


   private final Deferred launchReactionAsync(String str, FailsafeAlertEvent.Severity severity, boolean flag) {
      CompletableDeferred deferred = CompletableDeferredKt.CompletableDeferred(null);
      Vec3 pos = MinecraftAccessor.getPlayer().position();
      boolean isMajor = severity == FailsafeAlertEvent.Severity.Major;
      String island = SkyBlockProfileTracker.INSTANCE.getEntry().getSecondaryText();
      SessionTelemetryPayload payload = new SessionTelemetryPayload(str, isMajor, flag, island, pos.x, pos.y, pos.z);
      BackendRpcClient.INSTANCE.sendRpcRequest(
         (short)7,
         payload.getFlagByte(),
         (statusCode, responseBytes) -> FailsafeReactionEngine.resolveDeferredResult(
            deferred, ((Number)statusCode).byteValue(), (byte[])responseBytes
         )
      );
      return deferred;
   }

   public static final void setCallback(Function0 action) {
      callback = action;
   }

   @Subscribe
   public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
      this.updateReactionEngine();
   }

   private static final Unit resolveDeferredResult(CompletableDeferred completableDeferred, byte byteVal, byte[] byteVals) {
      if (byteVal == 2) {
         FailsafeGeneralFeature.INSTANCE.resetFailsafeState();
      }

      CompletableDeferred completableDeferred2 = completableDeferred;
      Object obj;
      if (byteVal == 0) {

         Object item;
         try {
            item = KotlinResultUtils.of(FailsafeReactionDecoder.INSTANCE.decodeReactionRecording(byteVals));
         } catch (Throwable throwable) {
            item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         obj = item;
         completableDeferred2 = completableDeferred;
      } else {
         obj = KotlinResultUtils.of(ResultKt.createFailure(new IllegalStateException("An unknown error occurred! Restart the client and try again.")));
      }

      completableDeferred2.complete(KotlinStdlib.resultBox(obj));
      return Unit.INSTANCE;
   }

   public static final Function0 getCallback() {
      return callback;
   }

   public static final Object executeAsync(FailsafeReactionEngine failsafeReactionEngine, Deferred deferred, Continuation continuation) {
      return failsafeReactionEngine.awaitReactionCompletion(deferred, continuation);
   }

   public static final void setActive(boolean flag) {
      active = flag;
   }

   public static final class AsyncContinuation extends ContinuationImpl {
      public Object state;
      public Object result;
      public final FailsafeReactionEngine this$0;
      public int count;

      public AsyncContinuation(FailsafeReactionEngine this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.count |= Integer.MIN_VALUE;
         return FailsafeReactionEngine.executeAsync(this.this$0, null, this);
      }
   }

   public static final class VineflowerDecompilationTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int count;
      public final Rotation rotation;

      public VineflowerDecompilationTask(Rotation rotation2, Continuation continuation) {
         super(2, continuation);
         this.rotation = rotation2;
      }

      @Override
      public final Object invokeSuspend(Object param1) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         try {
            switch (this.count) {
               case 0:
                  ResultKt.throwOnFailure(param1);
                  this.count = 1;
                  if (DelayKt.delay(111L, this) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  break;
               case 1:
                  ResultKt.throwOnFailure(param1);
                  break;
               case 2:
                  ResultKt.throwOnFailure(param1);
                  if ((Boolean)param1) {
                     FailsafeReactionEngine.setCount(FailsafeReactionEngine.getCount() + 1);
                  }
                  FailsafeReactionEngine.setSecondaryActive(false);
                  return Unit.INSTANCE;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            if (MacroLifecycleManager.INSTANCE.getActiveMacro() != null
               && Rotation.COMPANION.getRotationSecondary().computeDistance(this.rotation) > 7.0F) {
               NebulaChatLogger.processTextSecondary("Extending the playback...");
               FailsafeReactionPlayer.INSTANCE
                  .getCooldownTimer()
                  .setBaseDuration(DurationKt.toDuration(Random.Default.nextLong(800L, 1300L), DurationUnit.MILLISECONDS));
               if (FailsafeReactionPlayer.INSTANCE.isActive()) {
                  FailsafeReactionPlayer.INSTANCE.setState(false);
               }

               FailsafeReactionEngine.setActive(true);
               RotationController.INSTANCE.stopTask();
               Deferred deferred = FailsafeReactionEngine.resolvePendingTask(
                  FailsafeReactionEngine.INSTANCE, "universal", FailsafeAlertEvent.Severity.Major, true
               );
               this.count = 2;
               Object res = FailsafeReactionEngine.executeAsync(FailsafeReactionEngine.INSTANCE, deferred, this);
               if (res == coroutineSuspended) {
                  return coroutineSuspended;
               }
               if ((Boolean)res) {
                  FailsafeReactionEngine.setCount(FailsafeReactionEngine.getCount() + 1);
               }
               FailsafeReactionEngine.setSecondaryActive(false);
               return Unit.INSTANCE;
            }
            FailsafeReactionEngine.setSecondaryActive(false);
         } catch (CancellationException ignored) {
            FailsafeReactionEngine.setSecondaryActive(false);
            return Unit.INSTANCE;
         } catch (Throwable t) {
            FailsafeReactionEngine.setSecondaryActive(false);
            throw t;
         }

         if (!FailsafeReactionPlayer.INSTANCE.isActive() && FailsafeReactionEngine.getSecondaryActiveJob() == null) {
            Function0 cb = FailsafeReactionEngine.getCallback();
            if (cb != null) {
               cb.invoke();
            }
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new FailsafeReactionEngine.VineflowerDecompilationTask(this.rotation, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((FailsafeReactionEngine.VineflowerDecompilationTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class ResumingMacroTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final FailsafeAlertEvent.Severity entry;

      public ResumingMacroTask(FailsafeAlertEvent.Severity entry2, Continuation continuation) {
         super(2, continuation);
         this.entry = entry2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               if (this.entry == FailsafeAlertEvent.Severity.Minor) {
                  long val = DurationKt.toDuration(Random.Default.nextLong(400L, 700L), DurationUnit.MILLISECONDS);
                  Continuation continuation = this;
                  this.label = 1;
                  if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         FailsafeReactionEngine.updateFailsafeReaction(FailsafeReactionEngine.INSTANCE);
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            MacroBase macroBase = activeMacro;
            NebulaChatLogger.processTextSecondary("Resuming the macro " + macroBase.getMacroName() + "...");
            macroBase.unpause(MacroInterruptType.REACTION);
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new FailsafeReactionEngine.ResumingMacroTask(this.entry, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((FailsafeReactionEngine.ResumingMacroTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class InitialRotationTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public int label;
      public Object receiver;
      public final FailsafeAlertEvent entry;
      public final Deferred pendingTask;

      public InitialRotationTask(FailsafeAlertEvent entry2, Deferred pendingTask2, Continuation continuation) {
         super(2, continuation);
         this.entry = entry2;
         this.pendingTask = pendingTask2;
      }

      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      @Override
      public final Object invokeSuspend(Object obj) {
         Object ex;
         label128: {
            label116: {
               CoroutineScope scope;
               Object item;
               label108: {
                  label117: {
                     scope = (CoroutineScope)this.receiver;
                     item = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                     switch (this.label) {
                        case 0:
                           ResultKt.throwOnFailure(obj);

                           try {
                              long val = DurationKt.toDuration(Random.Default.nextLong(200L, 300L), DurationUnit.MILLISECONDS);
                              Continuation continuation = this;
                              this.receiver = scope;
                              this.label = 1;
                              ex = KotlinStdlib.delayDuration(val, continuation);
                           } catch (Exception ex2) {
                              ex = ex2;
                              break label128;
                           }

                           if (ex == item) {
                              return item;
                           }
                           break;
                        case 1:
                           try {
                              ResultKt.throwOnFailure(obj);
                              break;
                           } catch (Exception ex3) {
                              ex = ex3;
                              break label128;
                           }
                        case 2:
                           try {
                              ResultKt.throwOnFailure(obj);
                              break label117;
                           } catch (Exception ex4) {
                              ex = ex4;
                              break label128;
                           }
                        case 3:
                           Rotation state2 = (Rotation)this.state;

                           try {
                              ResultKt.throwOnFailure(obj);
                              break label116;
                           } catch (Exception ex5) {
                              ex = ex5;
                              break label128;
                           }
                        default:
                           throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                     }

                     try {
                        if (MacroLifecycleManager.INSTANCE.getActiveMacro() == null) {
                           return Unit.INSTANCE;
                        }

                        if (MinecraftAccessor.getPlayer().fishing == null) {
                           break label108;
                        }

                        InputController.INSTANCE.rightClick();
                        long val2 = DurationKt.toDuration(Random.Default.nextLong(300L, 400L), DurationUnit.MILLISECONDS);
                        Continuation continuation2 = this;
                        this.receiver = scope;
                        this.label = 2;
                        ex = KotlinStdlib.delayDuration(val2, continuation2);
                     } catch (Exception ex6) {
                        ex = ex6;
                        break label128;
                     }

                     if (ex == item) {
                        return item;
                     }
                  }

                  try {
                     if (MacroLifecycleManager.INSTANCE.getActiveMacro() == null) {
                        return Unit.INSTANCE;
                     }
                  } catch (Exception ex7) {
                     ex = ex7;
                     break label128;
                  }
               }

               try {
                  FailsafeReactionEngine.setSecondaryCount(MinecraftAccessor.getPlayer().getInventory().getSelectedSlot());
                  Object payload = this.entry.getPayload();
                  Object item2 = payload instanceof Map ? (payload instanceof Map ? (Map)payload : null).get("initialRotation") : null;
                  Rotation rotation = item2 instanceof Rotation ? (Rotation)item2 : null;
                  if (!(item2 instanceof Rotation)) {
                     NebulaChatLogger.logText("Cannot find initial rotation!");
                     rotation = Rotation.COMPANION.getRotationSecondary();
                  }

                  Rotation rotation2 = rotation;
                  FailsafeReactionEngine.setCallback(((kotlin.jvm.functions.Function0) () -> FailsafeReactionEngine.InitialRotationTask.resolveFinishedPlaying(this.entry, rotation2)));
                  Deferred pendingTask2 = this.pendingTask;
                  Continuation continuation3 = this;
                  this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                  this.state = SpillingKt.nullOutSpilledVariable(rotation2);
                  this.label = 3;
                  ex = FailsafeReactionEngine.executeAsync(FailsafeReactionEngine.INSTANCE, pendingTask2, continuation3);
               } catch (Exception ex8) {
                  ex = ex8;
                  break label128;
               }

               if (ex == item) {
                  return item;
               }
            }

            try {
               return Unit.INSTANCE;
            } catch (Exception ex9) {
               ex = ex9;
            }
         }

         Exception ex10 = (Exception)ex;
         if (!(ex10 instanceof CancellationException)) {
            NebulaChatLogger.logText("Reactions", "Failed to prepare failsafe reaction: " + ExceptionsKt.stackTraceToString(ex10));
            FailsafeReactionEngine.updateFailsafeReactionSecondary(FailsafeReactionEngine.INSTANCE);
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         FailsafeReactionEngine.InitialRotationTask initialRotationTask = new FailsafeReactionEngine.InitialRotationTask(this.entry, this.pendingTask, continuation);
         initialRotationTask.receiver = obj;
         return initialRotationTask;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((FailsafeReactionEngine.InitialRotationTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final Unit resolveFinishedPlaying(FailsafeAlertEvent failsafeAlertEvent, Rotation rotation) {
         NebulaChatLogger.processTextInternal("Finished playing failsafe reaction.");
         FailsafeReactionEngine.updateFailsafeReaction(FailsafeReactionEngine.INSTANCE, failsafeAlertEvent.getSeverity(), rotation);
         return Unit.INSTANCE;
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final Deferred pendingTask;

      public AsyncTask(Deferred pendingTask2, Continuation continuation) {
         super(2, continuation);
         this.pendingTask = pendingTask2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Object item;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               item = this.pendingTask;
               Continuation continuation = this;
               this.label = 1;
               item = ((Deferred)item).await(continuation);
               if (item == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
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
         return new FailsafeReactionEngine.AsyncTask(this.pendingTask, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((FailsafeReactionEngine.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
