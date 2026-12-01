package zip.nebula.client.feature.failsafes.detector;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.ExecutorsKt;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.world.inventory.MenuType;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.mining.DwarvenCommissionsMacroFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.GlaciteCommissionsMacroFeature;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.FailsafeReactionEngine;
import zip.nebula.client.feature.failsafes.FailsafeReactionPlayer;
import zip.nebula.client.feature.failsafes.reaction.FailsafeAlertsFeature;
public final class GuiOpenFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final GuiOpenFailsafeFeature INSTANCE = new GuiOpenFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String FAILSAFE_NAME = "Gui Open";
   public static final SettingCategory SETTING_CATEGORY = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static final ToggleSetting notifyOnCheckSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Notify On " + INSTANCE.getFailsafeName() + " Failsafe",
      "Send a system notification. Warning: DO NOT REACT to this check!",
      null,
      null,
      24,
      null
   );
   public static final CooldownTimer TRIGGER_COOLDOWN = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
   public static Job resumeJob;
   public static final Set ALLOWED_TITLES;

   @Override
   public String getFailsafeName() {
      return FAILSAFE_NAME;
   }




   @Override
   public void triggerFailsafe(Object obj) {
      FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 20, obj);
   }



   @Override
   public void resetDetector() {
      if (resumeJob != null) {
         KotlinStdlib.cancelJob(resumeJob, null, 1);
      }

      resumeJob = null;
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final void setResumeJob(Job job) {
      resumeJob = job;
   }

   @Subscribe
   private void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == MacroInterruptType.GUI_CHECK) {
         this.resetDetector();
      }
   }


   @Override
   public SettingCategory getSettingCategory() {
      return SETTING_CATEGORY;
   }












   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(GuiOpenFailsafeFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(GuiOpenFailsafeFeature.class, "notifyOnCheck", "getNotifyOnCheck()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      Object[] objs = new Object[]{
         DwarvenCommissionsMacroFeature.INSTANCE, GlaciteCommissionsMacroFeature.INSTANCE, MiningMacroFeature.INSTANCE, FarmingMacroFeature.INSTANCE
      };
      ALLOWED_TITLES = SetsKt.setOf(objs);
   }

   private boolean getNotifyOnCheck() {
      return (Boolean)notifyOnCheckSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

      try {
         Packet packet = receive.getPacket();
         if (!(packet instanceof ClientboundOpenScreenPacket)) {
            return;
         }

         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (MinecraftAccessor.getPlayer() == null
            || MinecraftAccessor.getLevel() == null
            || !INSTANCE.getEnabled()
            || activeMacro == null
            || activeMacro.isPausedOrTravelling()
            || !ALLOWED_TITLES.contains(activeMacro)
            || Objects.equals(activeMacro, FarmingMacroFeature.INSTANCE) && !FarmingMacroFeature.INSTANCE.isReadyPending()) {
            return;
         }

         if (!Objects.equals(((ClientboundOpenScreenPacket)packet).getType(), MenuType.GENERIC_9x1)
            && !Objects.equals(((ClientboundOpenScreenPacket)packet).getType(), MenuType.GENERIC_9x2)
            && !Objects.equals(((ClientboundOpenScreenPacket)packet).getType(), MenuType.GENERIC_9x3)
            && !Objects.equals(((ClientboundOpenScreenPacket)packet).getType(), MenuType.GENERIC_9x4)
            && !Objects.equals(((ClientboundOpenScreenPacket)packet).getType(), MenuType.GENERIC_9x5)
            && !Objects.equals(((ClientboundOpenScreenPacket)packet).getType(), MenuType.GENERIC_9x6)) {
            String str;
            Pair[] pairs;
            String text;
            label150: {
               str = ((ClientboundOpenScreenPacket)packet).getTitle().getString();
               pairs = new Pair[2];
               Screen screen = MinecraftAccessor.getInstance().gui.screen();
               if (screen != null) {
                  Class classVal = screen.getClass();
                  if (classVal != null) {
                     text = classVal.getSimpleName();
                     if (text != null) {
                        break label150;
                     }
                  }
               }

               text = "null";
            }

            pairs[0] = TuplesKt.to("oldScreen", text);
            pairs[1] = TuplesKt.to("newScreen", str);
            Map map = MapsKt.mapOf(pairs);
            if (MinecraftAccessor.getInstance().options.keyAttack.isDown()) {
               if (resumeJob != null) {
                  KotlinStdlib.cancelJob(resumeJob, null, 1);
               }

               INSTANCE.triggerFailsafe(map);
            }

            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> GuiOpenFailsafeFeature.pauseMacroForGuiCheck(activeMacro)));
            NebulaChatLogger.processText(INSTANCE.getFailsafeName() + " triggered! Pausing the macro temporarily. \u00a74\u00a7lDO NOT REACT to this check!");
            if (INSTANCE.getNotifyOnCheck() && TRIGGER_COOLDOWN.hasElapsed(true)) {
               FailsafeAlertsFeature.INSTANCE
                  .setText(INSTANCE.getFailsafeName() + " triggered! Heat: " + FailsafeTriggerState.INSTANCE.getCount() + ". DO NOT REACT to this check!");
            }

            MinecraftAccessor.getInstance().options.keyAttack.setDown(false);
            resumeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), ExecutorsKt.from(MinecraftAccessor.getInstance()), new GuiOpenFailsafeFeature.AutoResumeCoroutine(activeMacro, map, null));
            return;
         }
      } finally {
         // $VF: monitorexit
      }
   }


   public static final void pauseMacroForGuiCheck(MacroBase macroBase) {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() == macroBase) {
         macroBase.pause(MacroInterruptType.GUI_CHECK);
      }
   }

   public static final class AutoResumeCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final MacroBase macro;
      public final Map metadata;

      public AutoResumeCoroutine(MacroBase macro2, Map metadata2, Continuation continuation) {
         super(2, continuation);
         this.macro = macro2;
         this.metadata = metadata2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               long val = DurationKt.toDuration(RangesKt.random(new LongRange(1000L, 1700L), Random.Default), DurationUnit.MILLISECONDS);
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

         if (!FailsafeReactionEngine.INSTANCE.isActive() && !FailsafeReactionPlayer.INSTANCE.isActive()) {
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro != null) {
               MacroBase macroBase = activeMacro;
               MacroBase macro2 = this.macro;
               Map metadata2 = this.metadata;
               if (macroBase != macro2) {
                  return Unit.INSTANCE;
               }

               if (MinecraftAccessor.getInstance().gui.screen() == null && macroBase.getPauseReason() == MacroInterruptType.GUI_CHECK) {
                  NebulaChatLogger.processTextSecondary("Resuming the macro after GUI Open failsafe...");
                  NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> GuiOpenFailsafeFeature.AutoResumeCoroutine.resumeMacroIfSafe(macroBase)));
               } else if (MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen) {
                  GuiOpenFailsafeFeature.INSTANCE.triggerFailsafe(MapsKt.plus(metadata2, MapsKt.mapOf(TuplesKt.to("reason", "GUI still open"))));
                  LocalPlayer player = MinecraftAccessor.getPlayer();
                  if (player != null) {
                     player.closeContainer();
                  }
               }
            }

            GuiOpenFailsafeFeature.setResumeJob(null);
            return Unit.INSTANCE;
         } else {
            return Unit.INSTANCE;
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new GuiOpenFailsafeFeature.AutoResumeCoroutine(this.macro, this.metadata, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((GuiOpenFailsafeFeature.AutoResumeCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void resumeMacroIfSafe(MacroBase macroBase) {
         if (MacroLifecycleManager.INSTANCE.getActiveMacro() == macroBase && !FailsafeReactionEngine.INSTANCE.isActive() && !FailsafeReactionPlayer.INSTANCE.isActive()) {
            macroBase.unpause(MacroInterruptType.GUI_CHECK);
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
