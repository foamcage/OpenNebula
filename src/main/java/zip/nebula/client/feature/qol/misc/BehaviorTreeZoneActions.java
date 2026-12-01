package zip.nebula.client.feature.qol.misc;

import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlin.time.Clock;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.coroutines.DelayKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import zip.nebula.client.core.BehaviorTreeBlackboard;
import zip.nebula.client.core.BehaviorTreeBuilder;
import zip.nebula.client.core.BehaviorTreeStatus;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.feature.foraging.BehaviorTreeConditionDsl;
import zip.nebula.client.feature.foraging.BehaviorTreeSelectorBuilder;
import zip.nebula.client.feature.routes.engine.RouteActionBinder;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BehaviorTreeZoneActions {


   public static final void updateEntry(BehaviorTreeBuilder behaviorTreeBuilder, HubForestZone hubForestZone, long longVal, double doubleVal, long longVal2) {
      RouteActionBinder.bindAction(behaviorTreeBuilder, new BehaviorTreeZoneActions.VineflowerDecompilationTask(longVal, longVal2, hubForestZone, doubleVal, null));
   }


   public static void applyWithDefaults(BehaviorTreeBuilder behaviorTreeBuilder, HubForestZone hubForestZone, long longVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         longVal = DurationKt.toDuration(30, DurationUnit.SECONDS);
      }

      updateEntry(behaviorTreeBuilder, hubForestZone, longVal);
   }

   public static void applyWithDefaults(BehaviorTreeBuilder behaviorTreeBuilder, HubForestZone hubForestZone, long longVal, double doubleVal, long longVal2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         longVal = DurationKt.toDuration(30, DurationUnit.SECONDS);
      }

      if ((idx & 4) != 0) {
         doubleVal = 2.5;
      }

      if ((idx & 8) != 0) {
         longVal2 = DurationKt.toDuration(200, DurationUnit.MILLISECONDS);
      }

      updateEntry(behaviorTreeBuilder, hubForestZone, longVal, doubleVal, longVal2);
   }

   public static final void updateEntry(BehaviorTreeBuilder behaviorTreeBuilder, HubForestZone hubForestZone, long longVal) {
      BehaviorTreeSelectorBuilder behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      updateEntry(behaviorTreeSelectorBuilder, hubForestZone);
      applyWithDefaults(behaviorTreeSelectorBuilder, hubForestZone, longVal, 0.0, 0L, 12, null);
      behaviorTreeBuilder.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
   }

   static {
   }

   public static final void updateEntry(BehaviorTreeBuilder behaviorTreeBuilder, HubForestZone hubForestZone) {
      BehaviorTreeConditionDsl.addCondition(behaviorTreeBuilder, new BehaviorTreeZoneActions.AsyncTask(hubForestZone, null));
   }

   public static final class VineflowerDecompilationTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public Object secondaryState;
      public Object altState;
      public Object fallbackState;
      public Object extraState;
      public int count;
      public int secondaryCount;
      public int altCount;
      public final long timestamp;
      public final long secondaryTimestamp;
      public final HubForestZone hubForestZone;
      public final double amount;

      @Override
      public final Object invokeSuspend(Object param1) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Instant deadline;
         Instant stepDeadline = null;
         String waitingZoneName = null;
         boolean resumingStepWait = false;

         switch (this.altCount) {
            case 0:
               ResultKt.throwOnFailure(param1);
               deadline = KotlinStdlib.instantPlus(Clock.System.INSTANCE.now(), this.timestamp);
               break;
            case 1:
            case 2:
            case 3:
               deadline = (Instant)this.state;
               ResultKt.throwOnFailure(param1);
               break;
            case 4:
               waitingZoneName = (String)this.extraState;
               stepDeadline = (Instant)this.fallbackState;
               deadline = (Instant)this.state;
               ResultKt.throwOnFailure(param1);
               resumingStepWait = true;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         while (resumingStepWait || Clock.System.INSTANCE.now().compareTo(deadline) < 0) {
            if (!resumingStepWait) {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null && player.isPassenger()) {
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  this.state = deadline;
                  this.secondaryState = null;
                  this.altState = null;
                  this.fallbackState = null;
                  this.extraState = null;
                  this.altCount = 1;
                  if (KotlinStdlib.delayDuration(this.secondaryTimestamp, this) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  continue;
               }

               if (StringsKt.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), this.hubForestZone.getText(), true)) {
                  return BehaviorTreeStatus.SUCCESS;
               }

               HubForestZone currentZone = HubForestZone.Companion.getHubForest();
               if (currentZone == null) {
                  this.state = deadline;
                  this.secondaryState = null;
                  this.altState = null;
                  this.fallbackState = null;
                  this.extraState = null;
                  this.altCount = 2;
                  if (KotlinStdlib.delayDuration(this.secondaryTimestamp, this) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  continue;
               }

               int curOrd = currentZone.ordinal();
               int targetOrd = this.hubForestZone.ordinal();
               BlockPos portalPos;
               if (curOrd < targetOrd) {
                  portalPos = currentZone.getBlockPos();
                  if (portalPos == null) {
                     return BehaviorTreeStatus.FAILURE;
                  }
               } else if (curOrd > targetOrd) {
                  HubForestZone prevZone = (HubForestZone)CollectionsKt.getOrNull(HubForestZone.getEntries(), curOrd - 1);
                  portalPos = prevZone != null ? prevZone.getSecondaryBlockPos() : null;
                  if (portalPos == null) {
                     return BehaviorTreeStatus.FAILURE;
                  }
               } else {
                  return BehaviorTreeStatus.SUCCESS;
               }

               if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                  PathfindingEngine.handlePathfindingEngineAlt(
                     PathfindingEngine.INSTANCE,
                     SpatialTargetFactory.fromBlockPos(portalPos),
                     null,
                     new PathfindingEngine.Settings(
                        null, null, null, this.amount, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131063, null
                     ),
                     null,
                     10,
                     null
                  );
               }

               stepDeadline = KotlinStdlib.instantPlus(Clock.System.INSTANCE.now(), DurationKt.toDuration(15, DurationUnit.SECONDS));
               waitingZoneName = currentZone.getText();
            }

            resumingStepWait = false;
            while (Clock.System.INSTANCE.now().compareTo(stepDeadline) < 0) {
               if (!StringsKt.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), waitingZoneName, true)) {
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  this.state = deadline;
                  this.secondaryState = null;
                  this.altState = null;
                  this.fallbackState = null;
                  this.extraState = null;
                  this.altCount = 3;
                  if (DelayKt.delay(1500L, this) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  break;
               }

               this.state = deadline;
               this.secondaryState = null;
               this.altState = null;
               this.fallbackState = stepDeadline;
               this.extraState = waitingZoneName;
               this.altCount = 4;
               if (KotlinStdlib.delayDuration(this.secondaryTimestamp, this) == coroutineSuspended) {
                  return coroutineSuspended;
               }
            }
         }

         return StringsKt.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), this.hubForestZone.getText(), true)
            ? BehaviorTreeStatus.SUCCESS
            : BehaviorTreeStatus.FAILURE;
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((BehaviorTreeBlackboard)obj, (Continuation)obj2);
      }

      public VineflowerDecompilationTask(long timestamp2, long secondaryTimestamp2, HubForestZone hubForestZone2, double amount2, Continuation continuation) {
         super(2, continuation);
         this.timestamp = timestamp2;
         this.secondaryTimestamp = secondaryTimestamp2;
         this.hubForestZone = hubForestZone2;
         this.amount = amount2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new BehaviorTreeZoneActions.VineflowerDecompilationTask(this.timestamp, this.secondaryTimestamp, this.hubForestZone, this.amount, continuation);
      }

      public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
         return ((BehaviorTreeZoneActions.VineflowerDecompilationTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
      }
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final HubForestZone hubForestZone;

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               return Boolean.valueOf(StringsKt.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), this.hubForestZone.getText(), true));
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
         return ((BehaviorTreeZoneActions.AsyncTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((BehaviorTreeBlackboard)obj, (Continuation)obj2);
      }

      public AsyncTask(HubForestZone hubForestZone2, Continuation continuation) {
         super(2, continuation);
         this.hubForestZone = hubForestZone2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new BehaviorTreeZoneActions.AsyncTask(this.hubForestZone, continuation);
      }
   }
}
