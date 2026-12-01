package zip.nebula.client.feature.qol.misc;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import zip.nebula.client.core.BehaviorTreeBlackboard;
import zip.nebula.client.core.BehaviorTreeBuilder;
import zip.nebula.client.core.BehaviorTreeStatus;
import zip.nebula.client.feature.foraging.BehaviorTreeConditionDsl;
import zip.nebula.client.feature.foraging.BehaviorTreeSelectorBuilder;
import zip.nebula.client.feature.routes.engine.RouteActionBinder;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BehaviorTreeWarpActions {

   public static final void updateEntry(BehaviorTreeBuilder behaviorTreeBuilder, SkyBlockProfileTracker.Stage stage, long longVal, long longVal2) {
      RouteActionBinder.bindAction(behaviorTreeBuilder, new BehaviorTreeWarpActions.WarpTask(stage, longVal, longVal2, null));
   }

   public static final void updateEntry(BehaviorTreeBuilder behaviorTreeBuilder, List list) {
      BehaviorTreeConditionDsl.addCondition(behaviorTreeBuilder, new BehaviorTreeWarpActions.AsyncTask(list, null));
   }


   public static final void updateEntry(BehaviorTreeBuilder behaviorTreeBuilder, SkyBlockProfileTracker.Stage stage, long longVal) {
      BehaviorTreeSelectorBuilder behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      updateEntryAlt(behaviorTreeSelectorBuilder, stage);
      applyWithDefaults(behaviorTreeSelectorBuilder, stage, longVal, 0L, 4, null);
      behaviorTreeBuilder.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
   }

   public static final void updateEntryAlt(BehaviorTreeBuilder behaviorTreeBuilder, SkyBlockProfileTracker.Stage stage) {
      BehaviorTreeConditionDsl.addCondition(behaviorTreeBuilder, new BehaviorTreeWarpActions.SecondaryAsyncTask(stage, null));
   }

   public static void applyWithDefaults(BehaviorTreeBuilder behaviorTreeBuilder, SkyBlockProfileTracker.Stage stage, long longVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         longVal = DurationKt.toDuration(5, DurationUnit.SECONDS);
      }

      updateEntry(behaviorTreeBuilder, stage, longVal);
   }

   static {
   }

   public static void applyWithDefaults(BehaviorTreeBuilder behaviorTreeBuilder, SkyBlockProfileTracker.Stage stage, long longVal, long longVal2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         longVal = DurationKt.toDuration(5, DurationUnit.SECONDS);
      }

      if ((idx & 4) != 0) {
         longVal2 = DurationKt.toDuration(100, DurationUnit.MILLISECONDS);
      }

      updateEntry(behaviorTreeBuilder, stage, longVal, longVal2);
   }


   public static final void updateEntryExtra(BehaviorTreeBuilder behaviorTreeBuilder, SkyBlockProfileTracker.Stage... stages) {
      BehaviorTreeConditionDsl.addCondition(behaviorTreeBuilder, new BehaviorTreeWarpActions.AltAsyncTask(stages, null));
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final List items;

      public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
         return ((BehaviorTreeWarpActions.AsyncTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
               Iterable items2 = this.items;
               boolean flag = false;
               boolean matched;
               if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
                  matched = false;
               } else {
                  Iterator it = items2.iterator();

                  matched = false;
                  while (it.hasNext()) {

                     Object item = it.next();
                     String str = (String)item;
                     if (StringsKt.contains(deferred_text, str, true)) {
                        matched = true;
                        break;
                     }
                  }
               }

               return Boolean.valueOf(matched);
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((BehaviorTreeBlackboard)obj, (Continuation)obj2);
      }

      public AsyncTask(List items2, Continuation continuation) {
         super(2, continuation);
         this.items = items2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new BehaviorTreeWarpActions.AsyncTask(this.items, continuation);
      }
   }

   public static final class WarpTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public int label;
      public final SkyBlockProfileTracker.Stage entry;
      public final long timestamp;
      public final long secondaryTimestamp;

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Instant instant;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               NebulaChatLogger.valueWithDefaults("/warp " + this.entry.getAltText(), false, 2, null);
               instant = KotlinStdlib.instantPlus(System.INSTANCE.now(), this.timestamp);
               break;
            case 1:
               instant = (Instant)this.state;
               ResultKt.throwOnFailure(obj);
               break;
            case 2:
               instant = (Instant)this.state;
               ResultKt.throwOnFailure(obj);
               return BehaviorTreeStatus.SUCCESS;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         while (SkyBlockProfileTracker.INSTANCE.getEntry() != this.entry) {
            if (System.INSTANCE.now().compareTo(instant) > 0) {
               return BehaviorTreeStatus.FAILURE;
            }

            long secondaryTimestamp2 = this.secondaryTimestamp;
            Continuation continuation = this;
            this.state = instant;
            this.label = 1;
            if (KotlinStdlib.delayDuration(secondaryTimestamp2, continuation) == coroutineSuspended) {
               return coroutineSuspended;
            }
         }

         long val = DurationKt.toDuration(1, DurationUnit.SECONDS);
         Continuation continuation2 = this;
         this.state = SpillingKt.nullOutSpilledVariable(instant);
         this.label = 2;
         return KotlinStdlib.delayDuration(val, continuation2) == coroutineSuspended ? coroutineSuspended : BehaviorTreeStatus.SUCCESS;
      }

      public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
         return ((BehaviorTreeWarpActions.WarpTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((BehaviorTreeBlackboard)obj, (Continuation)obj2);
      }

      public WarpTask(SkyBlockProfileTracker.Stage entry2, long timestamp2, long secondaryTimestamp2, Continuation continuation) {
         super(2, continuation);
         this.entry = entry2;
         this.timestamp = timestamp2;
         this.secondaryTimestamp = secondaryTimestamp2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new BehaviorTreeWarpActions.WarpTask(this.entry, this.timestamp, this.secondaryTimestamp, continuation);
      }
   }

   public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final SkyBlockProfileTracker.Stage entry;

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               return Boolean.valueOf(SkyBlockProfileTracker.INSTANCE.getEntry() == this.entry);
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
         return ((BehaviorTreeWarpActions.SecondaryAsyncTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((BehaviorTreeBlackboard)obj, (Continuation)obj2);
      }

      public SecondaryAsyncTask(SkyBlockProfileTracker.Stage entry2, Continuation continuation) {
         super(2, continuation);
         this.entry = entry2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new BehaviorTreeWarpActions.SecondaryAsyncTask(this.entry, continuation);
      }
   }

   public static final class AltAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final SkyBlockProfileTracker.Stage[] innerArray;

      public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
         return ((BehaviorTreeWarpActions.AltAsyncTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               SkyBlockProfileTracker.Stage[] innerArray2 = this.innerArray;
               boolean flag = false;
               int idx = 0;
               int length = innerArray2.length;

               boolean matched;
               matched = false;
               for (; idx < length; idx++) {

                  SkyBlockProfileTracker.Stage stage = innerArray2[idx];
                  if (stage == SkyBlockProfileTracker.INSTANCE.getEntry()) {
                     matched = true;
                     break;
                  }

                  }

               return Boolean.valueOf(matched);
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((BehaviorTreeBlackboard)obj, (Continuation)obj2);
      }

      public AltAsyncTask(SkyBlockProfileTracker.Stage[] innerArray2, Continuation continuation) {
         super(2, continuation);
         this.innerArray = innerArray2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new BehaviorTreeWarpActions.AltAsyncTask(this.innerArray, continuation);
      }
   }
}
