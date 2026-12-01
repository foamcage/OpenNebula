package zip.nebula.client.network.telemetry;

import dev.cbyrne.kdiscordipc.KDiscordIPC;
import dev.cbyrne.kdiscordipc.core.error.ConnectionError;
import dev.cbyrne.kdiscordipc.core.event.Event;
import dev.cbyrne.kdiscordipc.core.event.impl.ReadyEvent;
import dev.cbyrne.kdiscordipc.data.activity.Activity;
import dev.cbyrne.kdiscordipc.data.activity.Activity.Assets;
import dev.cbyrne.kdiscordipc.data.activity.Activity.Timestamps;
import dev.cbyrne.kdiscordipc.data.activity.ActivityKt;
import dev.cbyrne.kdiscordipc.manager.impl.ActivityManager;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.random.Random;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.DelayKt;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowCollector;
import kotlinx.coroutines.flow.FlowKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.SharedConstants;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.skyblock.area.HypixelServerDetector;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class DiscordRpcManager {
   public static final DiscordRpcManager INSTANCE = new DiscordRpcManager();
   public static KDiscordIPC kDiscordIpc;
   public static boolean active;
   public static final long timestamp = System.currentTimeMillis();
   public static String text;
   public static String secondaryText;
   public static String altText;
   public static final String fallbackText;

   public static final Activity resolveActivity(DiscordRpcManager discordRpcManager) {
      return discordRpcManager.resolvePlayingSkyblock();
   }

   public final boolean isActive() {
      return active;
   }

   public final KDiscordIPC getKDiscordIpc() {
      return kDiscordIpc;
   }

   private Object executeAsync(Continuation continuation) {
      kDiscordIpc = KotlinReflectBridge.newSynthetic(KDiscordIPC.class, "(Ljava/lang/String;Lkotlin/jvm/functions/Function0;Lkotlinx/coroutines/CoroutineScope;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", "1189252459122655426", null, NebulaRuntime.getCLIENT_SCOPE(), 2, null);
      KDiscordIPC kDiscordIPC = kDiscordIpc;
      Function2 discordRpcTask = new DiscordRpcManager.DiscordRpcTask(null);
      Flow events = kDiscordIPC.getEvents();
      FlowKt.launchIn(FlowKt.onEach(new DiscordRpcManager.Entry(events), new DiscordRpcManager.SecondaryAsyncTask(kDiscordIPC, discordRpcTask, null)), kDiscordIPC.getScope());
      Object obj = KotlinReflectBridge.KDiscordIPC_connect$default(kDiscordIpc, 0, continuation, 1, null);
      return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
   }

   @Subscribe
   public final void onResumed(MacroLifecycleEvent.Resumed resumed) {
      this.setRunning(resumed.getMacro());
   }

   public final void updateActive() {
      if (!active && kDiscordIpc == null) {
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new DiscordRpcManager.VineflowerDecompilationTask(null));
      }
   }

   public final void setActive(boolean flag) {
      active = flag;
   }

   public static final Unit resolveNebulaDark(Activity activity) {
      activity.setAssets(
         new Assets(
            "nebula-dark",
            "Nebula Client " + NebulaClient.INSTANCE.getVERSION() + " " + SharedConstants.getCurrentVersion().name(),
            secondaryText,
            altText
         )
      );
      activity.setTimestamps(new Timestamps(timestamp, null));
      return Unit.INSTANCE;
   }

   public final void setRunning(MacroBase macroBase) {
      text = macroBase != null ? "Running " + macroBase.getMacroName() : null;
      if ((macroBase != null ? macroBase.getParentModule() : null) != null) {
         altText = macroBase.getParentModule().getModuleName();
      } else {
         secondaryText = null;
         altText = null;
      }
   }

   public static void applyWithDefaults(DiscordRpcManager discordRpcManager, MacroBase macroBase, int idx, Object obj) {
      if ((idx & 1) != 0) {
         macroBase = null;
      }

      discordRpcManager.setRunning(macroBase);
   }

   static {
      CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new DiscordRpcManager.AsyncTask(null));
      String[] strs = new String[]{
         "Touching grass",
         "Sweating in dungeons",
         "Socializing",
         "Chilling with the boys",
         "Counting stars",
         "Slaying dragons",
         "Taming dragons",
         "Feeling the hype",
         "Duping items",
         "Watching AutoBots",
         "Auction house sniping",
         "Exploring new islands",
         "Scoring insane dungeon runs",
         "Hunting down fairy souls",
         "Staring at auction timers",
         "Slapping Magma Boss",
         "Spamming chat",
         "Running dungeons blindfolded",
         "Begging for coins",
         "Playing for RNG drops",
         "Farming dandelions",
         "Denying visitors",
         "Petting pests",
         "Stuck in a Glacite Mineshaft",
         "Breaking trees in Galatea",
         "Flipping on the Bazaar",
         "Getting lost in the Crystal Hollows",
         "Dying to Necron",
         "Trying to get RNG drops",
         "Completing Slayers",
         "Abusing bugs",
         "Leveling up pets",
         "Falling into the void"
      };
      fallbackText = (String)CollectionsKt.random(SetsKt.setOf(strs), Random.Default);
   }

   private Activity resolvePlayingSkyblock() {
      String str;
      if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
         str = "Playing Skyblock";
      } else if (SkyBlockProfileTracker.INSTANCE.isActive()) {
         str = "Playing Hypixel";
      } else if (MinecraftAccessor.getPlayer() != null) {
         str = HypixelServerDetector.INSTANCE.getText();
         if (str == null) {
            str = "Singleplayer";
         }

         str = "Playing " + str;
      } else {
         str = "Idling in menu";
      }

      String text2 = str;
      str = text;
      if (text == null) {
         str = fallbackText;
      }

      String text3 = str;
      return ActivityKt.activity(text2, text3, ((kotlin.jvm.functions.Function1) activity -> DiscordRpcManager.resolveNebulaDark((dev.cbyrne.kdiscordipc.data.activity.Activity) activity)));
   }

   public static final Object executeAsync(DiscordRpcManager discordRpcManager, Continuation continuation) {
      return discordRpcManager.executeAsync(continuation);
   }

   @Subscribe
   public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
      applyWithDefaults(this, null, 1, null);
   }

   public static final class Entry implements Flow {
      public final Flow flow;

      public Entry(Flow flow2) {
         this.flow = flow2;
      }

      @Override
      public Object collect(FlowCollector flowCollector, Continuation continuation) {
         DiscordRpcManager.Entry.AsyncContinuation asyncContinuation;
         label26: {
            if (continuation instanceof DiscordRpcManager.Entry.AsyncContinuation) {
               asyncContinuation = (DiscordRpcManager.Entry.AsyncContinuation)continuation;
               if ((asyncContinuation.count & -2147483648) != 0) {
                  asyncContinuation.count -= Integer.MIN_VALUE;
                  break label26;
               }
            }

            asyncContinuation = new DiscordRpcManager.Entry.AsyncContinuation(this, continuation);
         }

         Object result = asyncContinuation.result;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (asyncContinuation.count) {
            case 0:
               ResultKt.throwOnFailure(result);
               boolean flag = false;
               Flow flow2 = this.flow;
               FlowCollector secondaryEntry = new DiscordRpcManager.Entry.SecondaryEntry(flowCollector);
               asyncContinuation.state = SpillingKt.nullOutSpilledVariable(flowCollector);
               asyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(asyncContinuation);
               asyncContinuation.altState = SpillingKt.nullOutSpilledVariable(flowCollector);
               asyncContinuation.count = 1;
               if (flow2.collect(secondaryEntry, asyncContinuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               boolean matched = false;
               FlowCollector altState = (FlowCollector)asyncContinuation.altState;
               DiscordRpcManager.Entry.AsyncContinuation secondaryState = (DiscordRpcManager.Entry.AsyncContinuation)asyncContinuation.secondaryState;
               flowCollector = (FlowCollector)asyncContinuation.state;
               ResultKt.throwOnFailure(result);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return Unit.INSTANCE;
      }

      public static final class SecondaryEntry implements FlowCollector {
         public final FlowCollector flowCollector;

         public SecondaryEntry(FlowCollector flowCollector2) {
            this.flowCollector = flowCollector2;
         }

         @Override
         public final Object emit(Object obj, Continuation continuation) {
            DiscordRpcManager.Entry.SecondaryEntry.AsyncContinuation asyncContinuation;
            label36: {
               if (continuation instanceof DiscordRpcManager.Entry.SecondaryEntry.AsyncContinuation) {
                  asyncContinuation = (DiscordRpcManager.Entry.SecondaryEntry.AsyncContinuation)continuation;
                  if ((asyncContinuation.count & -2147483648) != 0) {
                     asyncContinuation.count -= Integer.MIN_VALUE;
                     break label36;
                  }
               }

               asyncContinuation = new DiscordRpcManager.Entry.SecondaryEntry.AsyncContinuation(this, continuation);
            }

            Object result = asyncContinuation.result;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (asyncContinuation.count) {
               case 0:
                  ResultKt.throwOnFailure(result);
                  FlowCollector flowCollector2 = this.flowCollector;
                  boolean flag = false;
                  Continuation continuation2 = asyncContinuation;
                  boolean matched = false;
                  if (obj instanceof ReadyEvent) {
                     asyncContinuation.state = SpillingKt.nullOutSpilledVariable(obj);
                     asyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(asyncContinuation);
                     asyncContinuation.altState = SpillingKt.nullOutSpilledVariable(obj);
                     asyncContinuation.fallbackState = SpillingKt.nullOutSpilledVariable(flowCollector2);
                     asyncContinuation.count = 1;
                     if (flowCollector2.emit(obj, asyncContinuation) == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                  }
                  break;
               case 1:
                  boolean matched2 = false;
                  FlowCollector fallbackState = (FlowCollector)asyncContinuation.fallbackState;
                  Object altState = asyncContinuation.altState;
                  DiscordRpcManager.Entry.SecondaryEntry.AsyncContinuation secondaryState = (DiscordRpcManager.Entry.SecondaryEntry.AsyncContinuation)asyncContinuation.secondaryState;
                  obj = asyncContinuation.state;
                  ResultKt.throwOnFailure(result);
                  break;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            return Unit.INSTANCE;
         }

         public static final class AsyncContinuation extends ContinuationImpl {
            public Object result;
            public int count;
            public Object state;
            public Object secondaryState;
            public final DiscordRpcManager.Entry.SecondaryEntry this$0;
            public Object altState;
            public Object fallbackState;

            public AsyncContinuation(DiscordRpcManager.Entry.SecondaryEntry this0, Continuation continuation) {
               super(continuation);
               this.this$0 = this0;
            }

            @Override
            public final Object invokeSuspend(Object result2) {
               this.result = result2;
               this.count |= Integer.MIN_VALUE;
               return this.this$0.emit(null, this);
            }
         }
      }

      public static final class AsyncContinuation extends ContinuationImpl {
         public Object result;
         public int count;
         public final DiscordRpcManager.Entry this$0;
         public Object state;
         public Object secondaryState;
         public Object altState;

         @Override
         public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.collect(null, this);
         }

         public AsyncContinuation(DiscordRpcManager.Entry this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
         }
      }
   }

   public static final class DiscordRpcTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;

      @Override
      public final Object invokeSuspend(Object obj) {
         ReadyEvent receiver2 = (ReadyEvent)this.receiver;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               NebulaClient.INSTANCE
                  .getLOGGER()
                  .info("Discord RPC Ready! (" + receiver2.getData().getUser().getUsername() + ":" + receiver2.getData().getUser().getId() + ")");
               DiscordRpcManager.INSTANCE.setActive(true);
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      public final Object invokeCoroutine(ReadyEvent readyEvent, Continuation continuation) {
         return ((DiscordRpcManager.DiscordRpcTask)this.create(readyEvent, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((ReadyEvent)obj, (Continuation)obj2);
      }

      public DiscordRpcTask(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         DiscordRpcManager.DiscordRpcTask discordRpcTask = new DiscordRpcManager.DiscordRpcTask(continuation);
         discordRpcTask.receiver = obj;
         return discordRpcTask;
      }
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public int label;
      public Object receiver;

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((DiscordRpcManager.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         CoroutineScope receiver2 = (CoroutineScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               if (DiscordRpcManager.INSTANCE.isActive() && DiscordRpcManager.INSTANCE.getKDiscordIpc().getConnected()) {
                  if (ClientGeneralSettings.INSTANCE.getDiscordRpc()) {
                     Activity activity = DiscordRpcManager.resolveActivity(DiscordRpcManager.INSTANCE);
                     if (!Objects.equals(DiscordRpcManager.INSTANCE.getKDiscordIpc().getActivityManager().getActivity(), activity)) {
                        ActivityManager activityManager = DiscordRpcManager.INSTANCE.getKDiscordIpc().getActivityManager();
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.state = SpillingKt.nullOutSpilledVariable(activity);
                        this.label = 2;
                        if (activityManager.setActivity(activity, continuation) == coroutineSuspended) {
                           return coroutineSuspended;
                        }
                     }
                  } else {
                     ActivityManager activityManager2 = DiscordRpcManager.INSTANCE.getKDiscordIpc().getActivityManager();
                     Continuation continuation2 = this;
                     this.receiver = receiver2;
                     this.label = 3;
                     if (activityManager2.clearActivity(continuation2) == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                  }
               }
               break;
            case 2:
               Activity state2 = (Activity)this.state;
               ResultKt.throwOnFailure(obj);
               break;
            case 3:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         while (CoroutineScopeKt.isActive(receiver2)) {
            long val = DurationKt.toDuration(1, DurationUnit.SECONDS);
            Continuation continuation3 = this;
            this.receiver = receiver2;
            this.state = null;
            this.label = 1;
            if (KotlinStdlib.delayDuration(val, continuation3) == coroutineSuspended) {
               return coroutineSuspended;
            }

            if (DiscordRpcManager.INSTANCE.isActive() && DiscordRpcManager.INSTANCE.getKDiscordIpc().getConnected()) {
               if (ClientGeneralSettings.INSTANCE.getDiscordRpc()) {
                  Activity activity2 = DiscordRpcManager.resolveActivity(DiscordRpcManager.INSTANCE);
                  if (!Objects.equals(DiscordRpcManager.INSTANCE.getKDiscordIpc().getActivityManager().getActivity(), activity2)) {
                     ActivityManager activityManager3 = DiscordRpcManager.INSTANCE.getKDiscordIpc().getActivityManager();
                     Continuation continuation4 = this;
                     this.receiver = receiver2;
                     this.state = SpillingKt.nullOutSpilledVariable(activity2);
                     this.label = 2;
                     if (activityManager3.setActivity(activity2, continuation4) == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                  }
               } else {
                  ActivityManager activityManager4 = DiscordRpcManager.INSTANCE.getKDiscordIpc().getActivityManager();
                  continuation3 = this;
                  this.receiver = receiver2;
                  this.label = 3;
                  if (activityManager4.clearActivity(continuation3) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               }
            }
         }

         return Unit.INSTANCE;
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public AsyncTask(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         DiscordRpcManager.AsyncTask asyncTask = new DiscordRpcManager.AsyncTask(continuation);
         asyncTask.receiver = obj;
         return asyncTask;
      }
   }

   public static final class VineflowerDecompilationTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public int count;
      public Object receiver;

      @Override
      public final Object invokeSuspend(Object param1) {
         CoroutineScope scope = (CoroutineScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.count) {
            case 0:
               ResultKt.throwOnFailure(param1);
               break;
            case 1:
               try {
                  ResultKt.throwOnFailure(param1);
               } catch (ConnectionError.NoIPCFile ex) {
                  NebulaClient.INSTANCE.getLOGGER().error("Discord client not found!");
                  this.receiver = scope;
                  this.state = null;
                  this.count = 2;
                  if (DelayKt.delay(300_000L, this) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               } catch (Throwable ex) {
                  NebulaClient.INSTANCE.getLOGGER().error("Discord connection error!", ex);
                  this.receiver = scope;
                  this.state = null;
                  this.count = 3;
                  if (DelayKt.delay(30_000L, this) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               }
               break;
            case 2:
            case 3:
               ResultKt.throwOnFailure(param1);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         while (CoroutineScopeKt.isActive(scope)) {
            try {
               NebulaClient.INSTANCE.getLOGGER().info("Connecting to discord...");
               this.receiver = scope;
               this.state = null;
               this.count = 1;
               if (DiscordRpcManager.executeAsync(DiscordRpcManager.INSTANCE, this) == coroutineSuspended) {
                  return coroutineSuspended;
               }
            } catch (ConnectionError.NoIPCFile ex) {
               NebulaClient.INSTANCE.getLOGGER().error("Discord client not found!");
               this.receiver = scope;
               this.state = null;
               this.count = 2;
               if (DelayKt.delay(300_000L, this) == coroutineSuspended) {
                  return coroutineSuspended;
               }
            } catch (Throwable ex) {
               NebulaClient.INSTANCE.getLOGGER().error("Discord connection error!", ex);
               this.receiver = scope;
               this.state = null;
               this.count = 3;
               if (DelayKt.delay(30_000L, this) == coroutineSuspended) {
                  return coroutineSuspended;
               }
            }
         }

         return Unit.INSTANCE;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((DiscordRpcManager.VineflowerDecompilationTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public VineflowerDecompilationTask(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         DiscordRpcManager.VineflowerDecompilationTask vineflowerDecompilationTask = new DiscordRpcManager.VineflowerDecompilationTask(continuation);
         vineflowerDecompilationTask.receiver = obj;
         return vineflowerDecompilationTask;
      }
   }

   public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;
      public final KDiscordIPC this$0;
      public final Function2 biHandler;

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               Event receiver2 = (Event)this.receiver;
               CoroutineUtils.launch(this.this$0.getScope(), new DiscordRpcManager.SecondaryAsyncTask.AsyncTask(this.biHandler, receiver2, null));
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      public final Object invokeCoroutine(Event event, Continuation continuation) {
         return ((DiscordRpcManager.SecondaryAsyncTask)this.create(event, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((Event)obj, (Continuation)obj2);
      }

      public SecondaryAsyncTask(KDiscordIPC this0, Function2 biHandler2, Continuation continuation) {
         super(2, continuation);
         this.this$0 = this0;
         this.biHandler = biHandler2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         DiscordRpcManager.SecondaryAsyncTask secondaryAsyncTask = new DiscordRpcManager.SecondaryAsyncTask(this.this$0, this.biHandler, continuation);
         secondaryAsyncTask.receiver = obj;
         return secondaryAsyncTask;
      }

      public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public final Function2 biHandler;
         public final Event event;

         public AsyncTask(Function2 biHandler2, Event event2, Continuation continuation) {
            super(2, continuation);
            this.biHandler = biHandler2;
            this.event = event2;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  Function2 biHandler2 = this.biHandler;
                  Event event2 = this.event;
                  this.label = 1;
                  if (biHandler2.invoke(event2, this) == coroutineSuspended) {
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

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new DiscordRpcManager.SecondaryAsyncTask.AsyncTask(this.biHandler, this.event, continuation);
         }

         public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((DiscordRpcManager.SecondaryAsyncTask.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
         }
      }
   }
}
