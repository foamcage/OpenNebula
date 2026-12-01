package zip.nebula.client.feature.failsafes;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.util.math.CooldownTimer;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.detector.ChatMentionFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.DisconnectFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.DuplicatePlayerFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.EnvironmentChangeFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.FailedEtherwarpFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.FailedRodCastFailsafe;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
import zip.nebula.client.feature.failsafes.detector.GuiOpenFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.LowBpsFailsafe;
import zip.nebula.client.feature.failsafes.detector.PlayerGriefingFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.SkyBlockMenuFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.VelocityFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.WarpFailsafeFeature;
import zip.nebula.client.feature.failsafes.reaction.BlocksNotBreakingFailsafeFeature;
import zip.nebula.client.feature.failsafes.reaction.FailsafeAlertsFeature;
import zip.nebula.client.feature.failsafes.reaction.PlayerAlertFailsafeFeature;
public final class FailsafeGeneralFeature implements FeatureBase {
   public static final FailsafeGeneralFeature INSTANCE = new FailsafeGeneralFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(FailsafesModule.INSTANCE.getConfigManager(), "General", null, 2, null);
   public static final DropdownSetting failsafeTriggerActionDelegate;
   public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
   public static final CooldownTimer ALT_TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(30, DurationUnit.SECONDS));
   public static Job activeJob;
   public static final Map entries;
   public static final Map entriesMap = new LinkedHashMap();
   public static final Set secondaryEntries;

   public static final boolean canHandleInstant(Instant instant, Pair pair, Instant instant2) {
      return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, instant2), KotlinStdlib.durationUnbox((Duration)pair.getSecond()))
         > 0;
   }

   // $VF: Extended synchronized range to monitorexit
   private boolean shouldEntries(FailsafeDetector failsafeDetector) {
      Object pair = entries.get(failsafeDetector);
      if (pair == null) {
         return false;
      } else {
         Pair pair2 = ((Pair) pair);
         Map map = entriesMap;
         synchronized (map) {
            Instant instant2 = System.INSTANCE.now();
            Map map2 = entriesMap;
            Object obj = map2.get(failsafeDetector);
            if (obj == null) {
               Object arrayDeque = new ArrayDeque();
               map2.put(failsafeDetector, ((ArrayDeque) arrayDeque));
               pair = ((arrayDeque));
            } else {
               pair = obj;
            }

            Object arrayDeque2 = (pair);
            CollectionsKt.removeAll(((ArrayDeque) arrayDeque2), ((kotlin.jvm.functions.Function1) instant -> FailsafeGeneralFeature.canHandleInstant(instant2, pair2, (kotlin.time.Instant) instant)));
            ((ArrayDeque) arrayDeque2).addLast(instant2);
            return ((ArrayDeque) arrayDeque2).size() >= ((Number)pair2.getFirst()).intValue();
         }
      }
   }

   public final void updateActiveJob() {
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      activeJob = null;
   }


   @Subscribe
   private void onResumed(MacroLifecycleEvent.Resumed resumed) {
      if (resumed.getMacro().shouldAllowMovementKeys()) {
         Set set = SetsKt.plus(secondaryEntries, resumed.getMacro().getCustomFailsafes());
         Iterable iterable = set;

         for (Object item : iterable) {
            FailsafeDetector failsafeDetector = (FailsafeDetector)item;
            if (failsafeDetector.getEnabled()) {
               failsafeDetector.onMacroStart();
               ClientEventBus.processPayloadPrimary(failsafeDetector);
            }
         }
      }
   }

   public final int getFailsafeTriggerAction() {
      return ((Number)failsafeTriggerActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   public static void applyWithDefaults(FailsafeGeneralFeature failsafeGeneralFeature, FailsafeDetector failsafeDetector, int idx, Object obj, int index, Object obj2) {
      if ((index & 4) != 0) {
         obj = null;
      }

      failsafeGeneralFeature.triggerFailsafeAction(failsafeDetector, idx, obj);
   }





   @Override
   public SettingCategory getSettingCategory() {
      return generalCategory;
   }











   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(FailsafeGeneralFeature.class, "failsafeTriggerAction", "getFailsafeTriggerAction()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Alert, React & Continue", "Alert Only"};
      failsafeTriggerActionDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Failsafe Trigger Action", "What action to take when a failsafe is triggered.", strs, null, null, 48, null
      );
      Pair[] pairs = new Pair[]{
         TuplesKt.to(FailedEtherwarpFailsafeFeature.INSTANCE, TuplesKt.to(4, KotlinStdlib.durationBox(DurationKt.toDuration(5, DurationUnit.MINUTES)))),
         TuplesKt.to(DeathFailsafe.INSTANCE, TuplesKt.to(6, KotlinStdlib.durationBox(DurationKt.toDuration(7, DurationUnit.MINUTES)))),
         TuplesKt.to(VelocityFailsafeFeature.INSTANCE, TuplesKt.to(5, KotlinStdlib.durationBox(DurationKt.toDuration(4, DurationUnit.MINUTES)))),
         TuplesKt.to(FailedRodCastFailsafe.INSTANCE, TuplesKt.to(5, KotlinStdlib.durationBox(DurationKt.toDuration(5, DurationUnit.MINUTES)))),
         TuplesKt.to(BlocksNotBreakingFailsafeFeature.INSTANCE, TuplesKt.to(4, KotlinStdlib.durationBox(DurationKt.toDuration(5, DurationUnit.MINUTES)))),
         TuplesKt.to(LowBpsFailsafe.INSTANCE, TuplesKt.to(4, KotlinStdlib.durationBox(DurationKt.toDuration(5, DurationUnit.MINUTES))))
      };
      entries = MapsKt.mapOf(pairs);
      FailsafeDetector[] failsafeDetectors = new FailsafeDetector[]{
         WarpFailsafeFeature.INSTANCE,
         DisconnectFailsafeFeature.INSTANCE,
         TeleportFailsafeFeature.INSTANCE,
         RotationFailsafeFeature.INSTANCE,
         FailedEtherwarpFailsafeFeature.INSTANCE,
         VelocityFailsafeFeature.INSTANCE,
         DeathFailsafe.INSTANCE,
         GuiOpenFailsafeFeature.INSTANCE,
         SkyBlockMenuFailsafeFeature.INSTANCE,
         ChatMentionFailsafeFeature.INSTANCE,
         DuplicatePlayerFailsafeFeature.INSTANCE,
         EnvironmentChangeFailsafeFeature.INSTANCE,
         ItemChangeFailsafeFeature.INSTANCE,
         BlocksNotBreakingFailsafeFeature.INSTANCE,
         PlayerGriefingFailsafeFeature.INSTANCE,
         PlayerAlertFailsafeFeature.INSTANCE
      };
      secondaryEntries = SetsKt.setOf(failsafeDetectors);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf9c9f0}
    * JNI Export: {@code Java_zip_nebula_client_IlIlIIIIlIIIIIIllIIlIIlIIIlIIIIIIIIllllIIIIIlllllIIllIlllIIIllII__00024obliqa}
    * Original Class: {@code zip/nebula/client/IlIlIIIIlIIIIIIllIIlIIlIIIlIIIIIIIIllllIIIIIlllllIIllIlllIIIllII}
    */
   private static native void $obliqa();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9c9f0} ({@code Java_zip_nebula_client_IlIlIIIIlIIIIIIllIIlIIlIIIlIIIIIIIIllllIIIIIlllllIIllIlllIIIllII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIlIIIIlIIIIIIllIIlIIlIIIlIIIIIIIIllllIIIIIlllllIIllIlllIIIllII}
    * @jniSymbol {@code IIIlIllllIllllIIIIIlllllIIIlIIllllIlIIlllllIIIllIIlIlIIlIllIllII}
    */
   public final native void triggerFailsafeAction(FailsafeDetector failsafeDetector, int idx, Object obj);

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      FailsafeAlertsFeature.INSTANCE.updateFailsafeAlertsSecondary();
      Map map = entriesMap;
      synchronized (map){} // $VF: monitorenter 

      try {
         entriesMap.clear();
      } finally {
         // $VF: monitorexit
      }

      if (stopped.getMacro().shouldAllowMovementKeys()) {
         Set set = SetsKt.plus(secondaryEntries, stopped.getMacro().getCustomFailsafes());
         Iterable iterable = set;

         for (Object item : iterable) {
            FailsafeDetector failsafeDetector = (FailsafeDetector)item;
            ClientEventBus.processPayload(failsafeDetector);
            failsafeDetector.onMacroStop();
         }
      }
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9c9f0} ({@code Java_zip_nebula_client_IlIlIIIIlIIIIIIllIIlIIlIIIlIIIIIIIIllllIIIIIlllllIIllIlllIIIllII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIlIIIIlIIIIIIllIIlIIlIIIlIIIIIIIIllllIIIIIlllllIIllIlllIIIllII}
    * @jniSymbol {@code IIIIIlIllIIIllIIlIllIlllIIIIIlIlIIlIIlllIlIlIlIlIIllIllIIllIIlII}
    */
   public final native void resetFailsafeState();

   public static final class HeatTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final FailsafeDetector entry;
      public final int count;
      public final Object state;

      public HeatTask(FailsafeDetector entry2, int count2, Object state2, Continuation continuation) {
         super(2, continuation);
         this.entry = entry2;
         this.count = count2;
         this.state = state2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               long val = DurationKt.toDuration(20, DurationUnit.SECONDS);
               Continuation continuation = this;
               this.label = 1;
               if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         byte[] byteVals = RecordingFeature.INSTANCE.encodeReplayBuffer();
         if (byteVals != null) {
            int count2 = this.count;
            Object state2 = this.state;
            Map mapBuilder = MapsKt.createMapBuilder();
            mapBuilder.put("heat", Integer.valueOf(count2));
            if (state2 != null) {
               mapBuilder.put("extraData", state2.toString());
            }

            Map map = MapsKt.build(mapBuilder);
            NebulaTelemetryClient.INSTANCE.dispatchWebhookAttachment(byteVals, this.entry.getFailsafeName(), map);
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new FailsafeGeneralFeature.HeatTask(this.entry, this.count, this.state, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((FailsafeGeneralFeature.HeatTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
