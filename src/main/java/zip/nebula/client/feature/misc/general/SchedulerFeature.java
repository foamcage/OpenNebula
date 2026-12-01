package zip.nebula.client.feature.misc.general;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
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
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.SchedulerBreakEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.MiscModule;
import zip.nebula.client.ui.screen.core.ScheduledBreakScreen;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.MouseMovementSimulator;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SchedulerFeature implements FeatureBase {
   public static final SchedulerFeature INSTANCE = new SchedulerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory schedulerCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiscModule.INSTANCE.getConfigManager(), "Scheduler", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Scheduler", null, null, null, 28, null);
   public static final SliderSetting macroDurationSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 60, "Macro Duration", null, 3, 720, 0, DurationUnit.MINUTES, null, null, 420, null
   );
   public static final DropdownSetting actionDuringBreakDelegate;
   public static final ToggleSetting toggleAfterBreakSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Toggle After Break", null, null, null, 28, null);
   public static final SliderSetting breakDurationSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 60, "Break Duration", null, 3, 720, 0, DurationUnit.MINUTES, ((kotlin.jvm.functions.Function0) SchedulerFeature::shouldScheduler), null, 292, null
   );
   public static final SliderSetting randomSecondsSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 23, "Seconds with the minutes", null, 0, 60, 0, DurationUnit.SECONDS, ((kotlin.jvm.functions.Function0) SchedulerFeature::shouldSchedulerSafe), null, 260, null
   );
   public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(false);
   public static final MutableState activeMutableState = ComposeStateUtils.mutableStateOf(SchedulerFeature.SchedulePhase.Macroing);
   public static final MutableState currentMutableState = ComposeStateUtils.mutableStateOf(Instant.Companion.getDISTANT_PAST());
   public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   public static final MutableState primaryMutableState = ComposeStateUtils.mutableStateOf(null);

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean shouldScheduler() {
      return !INSTANCE.getToggleAfterBreak();
   }

   public final int getActionDuringBreak() {
      return ((Number)actionDuringBreakDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   private SchedulerFeature.SchedulePhase resolveSchedulePhase() {
      State state = activeMutableState;
      return (SchedulerFeature.SchedulePhase)state.getValue();
   }


   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      if (this.shouldSchedulerNow()) {
         this.handleScheduler(false);
      }
   }

   private void handleInstant(Instant instant) {
      MutableState state = currentMutableState;
      state.setValue(instant);
   }




   public final boolean canDuration(long longVal, Duration duration) {
      Instant instant = System.INSTANCE.now();
      if (KotlinStdlib.durationEquals(longVal, KotlinStdlib.durationZero())) {
         lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
         if (this.shouldSchedulerNow() && this.resolveSchedulePhase() == SchedulerFeature.SchedulePhase.Macroing) {
            this.handleInstant(instant);
         }

         return false;
      } else {
         boolean flag;
         label53: {
            if (duration != null) {
               Duration duration2 = this.getDuration();
               if (duration2 != null) {
                  long val = KotlinStdlib.durationUnbox(duration2);
                  flag = KotlinStdlib.durationCompare(val, KotlinStdlib.durationUnbox(duration)) <= 0;
               } else {
                  flag = false;
               }

               if (flag) {
                  flag = true;
                  break label53;
               }
            }

            flag = false;
         }

         boolean matched = flag;
         if (matched) {
            this.handleInstant(instant);
         }

         Instant instant2 = KotlinStdlib.instantPlus(instant, longVal);
         if (instant2.compareTo(lastTriggeredAt) > 0) {
            lastTriggeredAt = instant2;
         }

         return matched;
      }
   }

   public final SchedulerFeature.BreakState getBreakState() {
      State state = primaryMutableState;
      return (SchedulerFeature.BreakState)state.getValue();
   }

   private Instant resolveInstant() {
      State state = currentMutableState;
      return (Instant)state.getValue();
   }

   public final Duration getDuration() {
      if (this.getEnabled() && this.shouldSchedulerNow() && this.resolveSchedulePhase() == SchedulerFeature.SchedulePhase.Macroing) {
         long val = KotlinStdlib.instantMinus(System.INSTANCE.now(), this.resolveInstant());
         return (Duration)RangesKt.coerceAtLeast(
            KotlinStdlib.durationBox(KotlinStdlib.durationMinus(DurationKt.toDuration(this.getMacroDuration().intValue(), DurationUnit.MINUTES), val)),
            KotlinStdlib.durationBox(KotlinStdlib.durationZero())
         );
      } else {
         return null;
      }
   }

   public final void handleServerData(int idx, int index, ServerData serverData) {
      this.handleBreakState(
         new SchedulerFeature.BreakState(
            KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(idx, DurationUnit.MINUTES)),
            (long)idx * 60L + (long)index,
            serverData
         )
      );
   }

   public static boolean canSchedulerFeature(SchedulerFeature schedulerFeature, long longVal, Duration duration, int idx, Object obj) {
      if ((idx & 2) != 0) {
         duration = null;
      }

      return schedulerFeature.canDuration(longVal, duration);
   }

   @Subscribe
   private void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
      if (this.getBreakState() != null && screenOpenEvent.getScreen() instanceof DisconnectedScreen) {
         screenOpenEvent.cancel();
         MinecraftAccessor.getInstance().gui.setScreen(ScheduledBreakScreen.INSTANCE);
      }
   }

   private Number getMacroDuration() {
      return (Number)macroDurationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   public final void updateScheduler() {
      this.handleBreakState(null);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return schedulerCategory;
   }











   @Subscribe(
      priority = -100
   )
   private void onPre(MinecraftTickEvent.Pre pre) {
      if (this.shouldSchedulerNow()) {
         if (!MacroLifecycleManager.INSTANCE.hasState()) {
            this.handleScheduler(false);
         } else if (!this.getEnabled()) {
            if (this.resolveSchedulePhase() == SchedulerFeature.SchedulePhase.Break) {
               this.getServerData();
            }

            this.handleScheduler(false);
         } else if (System.INSTANCE.now().compareTo(lastTriggeredAt) >= 0) {
            switch (this.resolveSchedulePhase()) {
               case Macroing:
                  MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
                  if (!activeMacro.isPaused()
                     && activeMacro.shouldReturnBack()
                     && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), this.resolveInstant()), DurationKt.toDuration(this.getMacroDuration().intValue(), DurationUnit.MINUTES))
                        >= 0) {
                     if (this.getToggleAfterBreak()) {
                        NebulaChatLogger.processText("Scheduler", "Taking break for " + NebulaRuntime.resolveTextSecondary(this.getBreakDuration().intValue() * 60000));
                        this.handleSchedulePhase(SchedulerFeature.SchedulePhase.Break);
                        this.handleInstant(System.INSTANCE.now());
                        new SchedulerBreakEvent.BreakStarted().postEvent();
                        activeMacro.pause(MacroInterruptType.SCHEDULER);
                     } else {
                        NebulaChatLogger.processText("Scheduler", "Time is up! Disabling macro...");
                        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(activeMacro, MacroLifecycleManager.Mode.AUTOMATION);
                     }

                     MacroLifecycleManager.INSTANCE.processTarget();
                     switch (this.getActionDuringBreak()) {
                        case 1:
                           this.handleServerData(
                              this.getBreakDuration().intValue(), this.getRandomSeconds().intValue(), MinecraftAccessor.getInstance().getCurrentServer()
                           );
                           ClientLevel level = MinecraftAccessor.getInstance().level;
                           if (level != null) {
                              level.disconnect(Component.empty());
                           }
                           break;
                        case 2:
                           NebulaChatLogger.valueWithDefaults("/is", false, 2, null);
                     }
                  }
                  break;
               case Break:
                  if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), this.resolveInstant()), DurationKt.toDuration(this.getBreakDuration().intValue(), DurationUnit.MINUTES))
                     >= 0) {
                     this.handleSchedulePhase(SchedulerFeature.SchedulePhase.Macroing);
                     this.handleInstant(System.INSTANCE.now());
                     this.updateSchedulerNow();
                  }
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(SchedulerFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(SchedulerFeature.class, "macroDuration", "getMacroDuration()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SchedulerFeature.class, "actionDuringBreak", "getActionDuringBreak()I", 0),
         new PropertyReference1Impl(SchedulerFeature.class, "toggleAfterBreak", "getToggleAfterBreak()Z", 0),
         new PropertyReference1Impl(SchedulerFeature.class, "breakDuration", "getBreakDuration()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SchedulerFeature.class, "randomSeconds", "getRandomSeconds()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"None", "Disconnect", "Warp Island"};
      actionDuringBreakDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Action During Break", null, strs, null, null, 52, null);
   }

   @Subscribe
   private void onResumed(MacroLifecycleEvent.Resumed resumed) {
      if (this.getEnabled()) {
         this.handleScheduler(true);
         this.handleSchedulePhase(SchedulerFeature.SchedulePhase.Macroing);
         this.handleInstant(MacroLifecycleManager.INSTANCE.getLastUpdateInstant());
         NebulaChatLogger.processText(
            "Scheduler",
            "Running macro for "
               + NebulaRuntime.resolveTextPrimary(
                  NebulaRuntime.resolveTimestamp(
                     KotlinStdlib.durationMinus(DurationKt.toDuration(this.getMacroDuration().intValue(), DurationUnit.MINUTES), MacroLifecycleManager.INSTANCE.getTimestamp())
                  )
               )
         );
      }
   }

   public final ServerData getServerData() {
      SchedulerFeature.BreakState breakState = this.getBreakState();
      ServerData serverData = breakState != null ? breakState.getServerEntry() : null;
      if (this.resolveSchedulePhase() == SchedulerFeature.SchedulePhase.Break && MacroLifecycleManager.INSTANCE.hasState()) {
         this.handleSchedulePhase(SchedulerFeature.SchedulePhase.Macroing);
         this.handleInstant(System.INSTANCE.now());
         this.updateSchedulerNow();
      }

      this.updateScheduler();
      return serverData;
   }

   private boolean shouldSchedulerNow() {
      State state = mutableState;
      return (Boolean)state.getValue();
   }

   private Number getBreakDuration() {
      return (Number)breakDurationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private void handleBreakState(SchedulerFeature.BreakState breakState) {
      MutableState state = primaryMutableState;
      state.setValue(breakState);
   }

   private Number getRandomSeconds() {
      return (Number)randomSecondsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final boolean shouldSchedulerSafe() {
      return !INSTANCE.getToggleAfterBreak();
   }

   private void updateSchedulerNow() {
      new SchedulerBreakEvent.BreakEnded().postEvent();
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         activeMacro.unpause(MacroInterruptType.SCHEDULER);
      }
   }

   private boolean getToggleAfterBreak() {
      return (Boolean)toggleAfterBreakSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private void handleScheduler(boolean flag) {
      MutableState state = mutableState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }


   private void handleSchedulePhase(SchedulerFeature.SchedulePhase schedulePhase) {
      MutableState state = activeMutableState;
      state.setValue(schedulePhase);
   }

   public static final class BreakState {
      public final Instant endTime;
      public final long totalSeconds;
      public final ServerData serverEntry;
      public static final int COMPOSE_STABILITY = 8;

      public final long getTotalSeconds() {
         return this.totalSeconds;
      }

      public final Instant getEndTime() {
         return this.endTime;
      }

      public final ServerData getServerEntry() {
         return this.serverEntry;
      }

      public BreakState(Instant endTime2, long totalSeconds2, ServerData serverEntry2) {
         this.endTime = endTime2;
         this.totalSeconds = totalSeconds2;
         this.serverEntry = serverEntry2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SchedulerFeature.BreakState)) {
            return false;
         } else {
            SchedulerFeature.BreakState breakState = (SchedulerFeature.BreakState)other;
            if (!Objects.equals(this.endTime, breakState.endTime)) {
               return false;
            } else {
               return !(this.totalSeconds != breakState.totalSeconds) && (Objects.equals(this.serverEntry, breakState.serverEntry));
            }
         }
      }

      @Override
      public String toString() {
         ServerData serverEntry2 = this.serverEntry;
         long totalSeconds2 = this.totalSeconds;
         Instant endTime2 = this.endTime;
         return "BreakState(endTime=" + endTime2 + ", totalSeconds=" + totalSeconds2 + ", serverEntry=" + serverEntry2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.endTime.hashCode();
         idx = idx * 31 + Long.hashCode(this.totalSeconds);
         return idx * 31 + (this.serverEntry == null ? 0 : this.serverEntry.hashCode());
      }
   }

   public static enum SchedulePhase {
      Macroing,
      Break;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   
}
