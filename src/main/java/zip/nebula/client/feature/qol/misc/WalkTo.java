package zip.nebula.client.feature.qol.misc;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.time.Clock.System;
import kotlin.time.Instant;
import zip.nebula.client.core.BehaviorTaskNode;
import zip.nebula.client.core.BehaviorTaskRunner;
import zip.nebula.client.core.BehaviorTreeBlackboard;
import zip.nebula.client.core.BehaviorTreeStatus;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.engine.PathTargetSource;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class WalkTo extends BehaviorTaskNode {
   public final PathTargetSource entry;
   public final Double amount;
   public final PathfindingEngine.Settings secondaryEntry;
   public final int count;
   public final long timestamp;
   public static final int secondaryCount = BehaviorTaskNode.COMPOSE_STABILITY | PathfindingEngine.Settings.COUNTER;

   @Override
   public BehaviorTaskRunner createExecutor(BehaviorTreeBlackboard behaviorTreeBlackboard) {
      return new WalkTo.WalkToExecution(this, behaviorTreeBlackboard);
   }

   public final PathfindingEngine.Settings getSecondaryEntry() {
      return this.secondaryEntry;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final Double getAmount() {
      return this.amount;
   }

   public WalkTo(PathTargetSource pathTargetSource, Double doubleVal, PathfindingEngine.Settings settings, int idx, long longVal, DefaultConstructorMarker defaultMarker) {
      this(pathTargetSource, doubleVal, settings, idx, longVal);
   }

   public WalkTo(PathTargetSource entry2, Double amount2, PathfindingEngine.Settings secondaryEntry2, int count2, long timestamp2) {
      this.entry = entry2;
      this.amount = amount2;
      this.secondaryEntry = secondaryEntry2;
      this.count = count2;
      this.timestamp = timestamp2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WalkTo)) {
         return false;
      } else {
         WalkTo walkTo = (WalkTo)other;
         if (!Objects.equals(this.entry, walkTo.entry)) {
            return false;
         } else if (!Intrinsics.areEqual(this.amount, walkTo.amount)) {
            return false;
         } else if (!Objects.equals(this.secondaryEntry, walkTo.secondaryEntry)) {
            return false;
         } else {
            return !(this.count != walkTo.count) && (KotlinStdlib.durationEquals(this.timestamp, walkTo.timestamp));
         }
      }
   }

   @Override
   public String toString() {
      PathTargetSource entry2 = this.entry;
      Double amount2 = this.amount;
      PathfindingEngine.Settings secondaryEntry2 = this.secondaryEntry;
      int count2 = this.count;
      String str = KotlinStdlib.durationToString(this.timestamp);
      int idx = count2;
      PathfindingEngine.Settings settings = secondaryEntry2;
      Double value = amount2;
      PathTargetSource pathTargetSource = entry2;
      return "WalkTo(target=" + pathTargetSource + ", distance=" + value + ", settings=" + settings + ", maxRetries=" + idx + ", retryDelay=" + str + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.entry.hashCode();
      idx = idx * 31 + (this.amount == null ? 0 : this.amount.hashCode());
      idx = idx * 31 + this.secondaryEntry.hashCode();
      idx = idx * 31 + Integer.hashCode(this.count);
      return idx * 31 + KotlinReflectBridge.Duration_hashCode_impl(this.timestamp);
   }

   public final int getCount() {
      return this.count;
   }

   public final PathTargetSource getEntry() {
      return this.entry;
   }

   public final static class WalkToExecution extends BehaviorTaskRunner {
      public BehaviorTreeStatus status;
      public int retryCount;
      public Instant lastFailureTime;
      public boolean waitingForRetry;

      public WalkToExecution(WalkTo walkTo, BehaviorTreeBlackboard behaviorTreeBlackboard) {
         super(walkTo, behaviorTreeBlackboard);
      }

      @Override
      public Object executeNode(Continuation continuation) {
         if (this.status == BehaviorTreeStatus.SUCCESS) {
            return BehaviorTreeStatus.SUCCESS;
         } else if (this.status == BehaviorTreeStatus.FAILURE && this.retryCount >= ((WalkTo)this.getRouteNode()).getCount()) {
            return BehaviorTreeStatus.FAILURE;
         } else {
            if (this.waitingForRetry && this.lastFailureTime != null) {
               long val = KotlinStdlib.instantMinus(System.INSTANCE.now(), this.lastFailureTime);
               if (KotlinStdlib.durationCompare(val, ((WalkTo)this.getRouteNode()).getTimestamp()) < 0) {
                  return BehaviorTreeStatus.RUNNING;
               }

               this.waitingForRetry = false;
            }

            SpatialTarget spatialTarget = ((WalkTo)this.getRouteNode()).getEntry().resolveNavigationTarget();
            Double amount2 = ((WalkTo)this.getRouteNode()).getAmount();
            if (amount2 != null) {
               double value = amount2.doubleValue();
               double distance = MinecraftAccessor.getPlayer().position().distanceTo(spatialTarget.getTargetPosition());
               if (distance < value) {
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  this.status = BehaviorTreeStatus.SUCCESS;
                  return BehaviorTreeStatus.SUCCESS;
               }
            }

            PathfindingEngine.handlePathfindingEngineAlt(
               PathfindingEngine.INSTANCE,
               spatialTarget,
               null,
               PathfindingEngine.Settings.copyWithDefaults(
                  ((WalkTo)this.getRouteNode()).getSecondaryEntry(),
                  ((Runnable) () -> WalkTo.WalkToExecution.handleArrivalSuccess(this)),
                  ((kotlin.jvm.functions.Function1) str -> WalkTo.WalkToExecution.handleWalkFailure(this, (java.lang.String) str)),
                  null,
                  0.0,
                  null,
                  null,
                  0.0,
                  false,
                  0L,
                  null,
                  null,
                  null,
                  null,
                  null,
                  null,
                  null,
                  false,
                  131068,
                  null
               ),
               null,
               10,
               null
            );
            return BehaviorTreeStatus.RUNNING;
         }
      }

      public static final void handleArrivalSuccess(WalkTo.WalkToExecution walkToExecution) {
         Runnable callback = ((WalkTo)walkToExecution.getRouteNode()).getSecondaryEntry().getCallback();
         if (callback != null) {
            callback.run();
         }

         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         walkToExecution.status = BehaviorTreeStatus.SUCCESS;
      }

      public static final Unit handleWalkFailure(WalkTo.WalkToExecution walkToExecution, String str) {
         int idx = walkToExecution.retryCount++;
         NebulaChatLogger.processTextPrimary("WalkTo failed, retry " + walkToExecution.retryCount + "/" + ((WalkTo)walkToExecution.getRouteNode()).getCount());
         if (walkToExecution.retryCount >= ((WalkTo)walkToExecution.getRouteNode()).getCount()) {
            Function1 handlerCallback = ((WalkTo)walkToExecution.getRouteNode()).getSecondaryEntry().getHandlerCallback();
            if (handlerCallback != null) {
               handlerCallback.invoke(str);
            }

            walkToExecution.status = BehaviorTreeStatus.FAILURE;
         } else {
            walkToExecution.lastFailureTime = System.INSTANCE.now();
            walkToExecution.waitingForRetry = true;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         }

         return Unit.INSTANCE;
      }
   }
}
