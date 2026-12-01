package zip.nebula.client.feature.failsafes.reaction;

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
import zip.nebula.client.NebulaClient;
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
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ModerationEvents.BanwaveEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.misc.general.SchedulerFeature;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.MiscModule;
import zip.nebula.client.ui.hud.overlay.NotificationSeverity;
import zip.nebula.client.ui.hud.overlay.ToastNotificationManager;
import zip.nebula.client.ui.screen.AltMainMenuScreen;
import zip.nebula.client.ui.screen.core.BanwaveBreakScreen;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.MouseMovementSimulator;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.detector.FailsafeTriggerState;
public final class BanwaveHandlerFeature implements FeatureBase {
   public static final BanwaveHandlerFeature INSTANCE = new BanwaveHandlerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory banwaveHandlerCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiscModule.INSTANCE.getConfigManager(), "Banwave Handler", null, 2, null);
   public static final DropdownSetting actionDelegate;
   public static final SliderSetting temporaryDisconnectTimeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 60, "Temporary Disconnect Time", null, 30, 180, 0, DurationUnit.MINUTES, ((kotlin.jvm.functions.Function0) BanwaveHandlerFeature::shouldAction), null, 292, null
   );
   public static final SliderSetting randomAddedTimeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 15, "Random Added Time", null, 5, 30, 0, DurationUnit.MINUTES, ((kotlin.jvm.functions.Function0) BanwaveHandlerFeature::shouldActionNow), null, 292, null
   );
   public static final ToggleSetting sendNotificationSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Send notification", null, null, null, 28, null);
   public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(BanwaveHandlerFeature.BreakPhase.Idle);
   public static BanwaveHandlerFeature.Session session;
   public static CooldownTimer sessionTimer = new CooldownTimer(
      DurationKt.toDuration(1, DurationUnit.MINUTES),
      KotlinStdlib.durationZero(),
      DurationKt.toDuration(2, DurationUnit.MINUTES),
      null
   );
   public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   public static final CooldownTimer cooldownTimer;
   public static final MutableState activeMutableState = ComposeStateUtils.mutableStateOf(null);

   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
      if (Objects.equals(session != null ? session.getMacro() : null, stopped.getMacro())) {
         this.updateActionNow();
      }
   }

   public final void setAction(boolean flag) {
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> BanwaveHandlerFeature.handleAction(flag)));
   }

   @Subscribe
   private void onBanwaveEvent(BanwaveEvent banwaveEvent) {
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) BanwaveHandlerFeature::updateActionSafe));
   }

   public final BanwaveHandlerFeature.BreakState getBreakState() {
      State state = activeMutableState;
      return (BanwaveHandlerFeature.BreakState)state.getValue();
   }

   public static final void handleComponent(FailsafeTriggerEvent failsafeTriggerEvent) {
      if (!failsafeTriggerEvent.isCancelled() && INSTANCE.getAction() != 0) {
         lastTriggeredAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(5, DurationUnit.MINUTES));
         SchedulerFeature.INSTANCE
            .canDuration(DurationKt.toDuration(5, DurationUnit.MINUTES), KotlinStdlib.durationBox(DurationKt.toDuration(5, DurationUnit.MINUTES)));
         if (INSTANCE.resolveBreakPhase() != BanwaveHandlerFeature.BreakPhase.Idle) {
            if (!INSTANCE.hasAction()) {
               INSTANCE.updateActionNow();
            } else {
               INSTANCE.handleActionAlt(DurationKt.toDuration(5, DurationUnit.MINUTES));
               NebulaChatLogger.processTextPrimary("Banwave", "Failsafe triggered, delaying banwave action.");
            }
         }
      }
   }

   public static final void updateAction() {
      SkyblockMacroBase skyblockMacroBase;
      label31: {
         if (session != null) {
            skyblockMacroBase = session.getMacro();
            if (skyblockMacroBase != null) {
               SkyblockMacroBase skyblockMacroBase2 = skyblockMacroBase;
               skyblockMacroBase = INSTANCE.resolveBreakPhase() != BanwaveHandlerFeature.BreakPhase.Waiting ? skyblockMacroBase2 : null;
               break label31;
            }
         }

         skyblockMacroBase = null;
      }

      SkyblockMacroBase skyblockMacroBase3 = skyblockMacroBase;
      INSTANCE.updateActionNow();
      if (skyblockMacroBase3 != null && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), skyblockMacroBase3)) {
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(skyblockMacroBase3, MacroLifecycleManager.Mode.USER);
      }

      MinecraftAccessor.getInstance().gui.setScreen(AltMainMenuScreen.INSTANCE);
   }

   private void updateActionNow() {
      this.handleBreakPhase(BanwaveHandlerFeature.BreakPhase.Idle);
      session = null;
      this.handleBreakState(null);
      lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
      SchedulerFeature.canSchedulerFeature(
         SchedulerFeature.INSTANCE, KotlinStdlib.durationZero(), null, 2, null
      );
      if (Objects.equals(MinecraftAccessor.getInstance().gui.screen(), BanwaveBreakScreen.INSTANCE)) {
         MinecraftAccessor.getInstance().gui.setScreen(null);
      }
   }

   @Subscribe(
      priority = -1000
   )
   private void onFailsafeTriggerEvent(FailsafeTriggerEvent failsafeTriggerEvent) {
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> BanwaveHandlerFeature.handleComponent(failsafeTriggerEvent)));
   }


   public static final void updateActionSafe() {
      cooldownTimer.reset();
      if (INSTANCE.resolveBreakPhase() == BanwaveHandlerFeature.BreakPhase.Idle && INSTANCE.getAction() != 0) {
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro instanceof SkyblockMacroBase) {
            SkyblockMacroBase skyblockMacroBase = (activeMacro instanceof SkyblockMacroBase ? (SkyblockMacroBase)activeMacro : null);
            long val = KotlinStdlib.durationUnbox((Duration)RangesKt.coerceAtLeast(
                  KotlinStdlib.durationBox(KotlinStdlib.instantMinus(lastTriggeredAt, System.INSTANCE.now())),
                  KotlinStdlib.durationBox(KotlinStdlib.durationZero())
               ));
            if (!KotlinStdlib.durationEquals(val, KotlinStdlib.durationZero())
               || !skyblockMacroBase.isPaused() && FailsafeTriggerState.INSTANCE.getCount() <= 20) {
               session = new BanwaveHandlerFeature.Session(skyblockMacroBase, MacroLifecycleManager.INSTANCE.getLastUpdateInstant(), MinecraftAccessor.getInstance().getCurrentServer());
               INSTANCE.handleBreakPhase(BanwaveHandlerFeature.BreakPhase.Waiting);
               CooldownTimer cooldownTimer2 = new CooldownTimer(
                  DurationKt.toDuration(1, DurationUnit.MINUTES),
                  KotlinStdlib.durationZero(),
                  DurationKt.toDuration(2, DurationUnit.MINUTES),
                  null
               );
               cooldownTimer2.reset();
               sessionTimer = cooldownTimer2;
               INSTANCE.handleActionAlt(val);
               if (SchedulerFeature.INSTANCE
                  .canDuration(sessionTimer.getRemainingDuration(), KotlinStdlib.durationBox(DurationKt.toDuration(5, DurationUnit.MINUTES)))) {
                  NebulaChatLogger.processText("Banwave", "Scheduler timer reset because it had less than 5 minutes left.");
               }

               String str = KotlinStdlib.durationCompare(val, KotlinStdlib.durationZero())
                     > 0
                  ? "Detected banwave after a failsafe, waiting before disconnecting."
                  : "Detected banwave, disconnecting shortly.";
               NebulaChatLogger.processTextPrimary("Banwave", str);
               if (INSTANCE.getSendNotification()) {
                  DesktopNotificationService.INSTANCE.processText("Banwave", str);
                  ToastNotificationManager.showToastWithDefaults(ToastNotificationManager.INSTANCE, "Banwave", str, NotificationSeverity.WARNING, 30000L, null, 16, null);
               }
            }
         }
      }
   }




   public static final Unit updateBanwave() {
      NebulaChatLogger.processTextPrimary(
         "Banwave", "There is an ongoing banwave right now! It's highly recommended to stop macroing and disconnect for at least 2 hours."
      );
      return Unit.INSTANCE;
   }

   public static final boolean shouldAction() {
      return INSTANCE.getAction() != 1;
   }

   private BanwaveHandlerFeature.BreakPhase resolveBreakPhase() {
      State state = mutableState;
      return (BanwaveHandlerFeature.BreakPhase)state.getValue();
   }

   private boolean hasAction() {
      boolean flag;
      if (session != null) {
         BanwaveHandlerFeature.Session session2 = session;
         flag = Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), session2.getMacro())
            && Objects.equals(MacroLifecycleManager.INSTANCE.getLastUpdateInstant(), session2.getStartTime());
      } else {
         flag = false;
      }

      return flag;
   }

   private void updateActionDirect() {
      if (session == null) {
         this.updateActionNow();
      } else {
         BanwaveHandlerFeature.Session session2 = session;
         long val = KotlinStdlib.durationUnbox((Duration)RangesKt.coerceAtLeast(
               KotlinStdlib.durationBox(KotlinStdlib.instantMinus(lastTriggeredAt, System.INSTANCE.now())),
               KotlinStdlib.durationBox(KotlinStdlib.durationZero())
            ));
         if (KotlinStdlib.durationCompare(val, KotlinStdlib.durationZero()) > 0) {
            this.handleActionAlt(val);
         } else if (!session2.getMacro().isPaused() && FailsafeTriggerState.INSTANCE.getCount() <= 20) {
            String str;
            switch (this.getAction()) {
               case 1:
                  str = "Paused " + session2.getMacro().getMacroName() + " and disconnected temporarily due to banwave.";
                  break;
               case 2:
                  str = "Stopped " + session2.getMacro().getMacroName() + " and disconnected due to banwave.";
                  break;
               default:
                  return;
            }

            String text = str;
            NebulaChatLogger.processTextPrimary("Banwave", text);
            if (this.getSendNotification()) {
               DesktopNotificationService.INSTANCE.processText("Banwave", text);
            }

            if (this.getAction() == 2) {
               this.updateActionNow();
               MacroLifecycleManager.INSTANCE.scheduleMacroTransition(session2.getMacro(), MacroLifecycleManager.Mode.AUTOMATION);
               ClientLevel level = MinecraftAccessor.getLevel();
               if (level != null) {
                  level.disconnect(Component.empty());
               }
            } else {
               session2.getMacro().pause(MacroInterruptType.BANWAVE);
               this.handleBreakPhase(BanwaveHandlerFeature.BreakPhase.Disconnected);
               CooldownTimer cooldownTimer2 = new CooldownTimer(
                  DurationKt.toDuration(this.getTemporaryDisconnectTime().intValue(), DurationUnit.MINUTES),
                  KotlinStdlib.durationZero(),
                  DurationKt.toDuration(this.getRandomAddedTime().intValue(), DurationUnit.MINUTES),
                  null
               );
               cooldownTimer2.reset();
               sessionTimer = cooldownTimer2;
               this.updateActionFast();
               SchedulerFeature.canSchedulerFeature(
                  SchedulerFeature.INSTANCE,
                  KotlinStdlib.durationPlus(sessionTimer.getEffectiveDuration(), DurationKt.toDuration(1, DurationUnit.MINUTES)),
                  null,
                  2,
                  null
               );
               ClientLevel level2 = MinecraftAccessor.getLevel();
               if (level2 != null) {
                  level2.disconnect(NebulaChatLogger.resolveLabelComponent(text));
               }
            }
         } else {
            this.handleActionAlt(DurationKt.toDuration(1, DurationUnit.MINUTES));
            SchedulerFeature.INSTANCE
               .canDuration(sessionTimer.getRemainingDuration(), KotlinStdlib.durationBox(DurationKt.toDuration(5, DurationUnit.MINUTES)));
         }
      }
   }


   public static final void handleAction(boolean flag) {
      if (session == null) {
         INSTANCE.updateActionNow();
      } else {
         BanwaveHandlerFeature.Session session2 = session;
         if (!INSTANCE.hasAction()) {
            INSTANCE.updateActionNow();
         } else if (INSTANCE.resolveBreakPhase() != BanwaveHandlerFeature.BreakPhase.Returning || flag) {
            INSTANCE.handleBreakPhase(BanwaveHandlerFeature.BreakPhase.Returning);
            NebulaClient.INSTANCE.getLOGGER().info("Banwave: Reconnecting and returning after banwave break.");
            session2.getMacro().continueAfterBreak("banwave break", true, session2.getServerEntry());
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return banwaveHandlerCategory;
   }

   private int getAction() {
      return ((Number)actionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }











   private void handleBreakState(BanwaveHandlerFeature.BreakState breakState) {
      MutableState state = activeMutableState;
      state.setValue(breakState);
   }

   public static final boolean shouldActionNow() {
      return INSTANCE.getAction() != 1;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(BanwaveHandlerFeature.class, "action", "getAction()I", 0),
         new PropertyReference1Impl(BanwaveHandlerFeature.class, "temporaryDisconnectTime", "getTemporaryDisconnectTime()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BanwaveHandlerFeature.class, "randomAddedTime", "getRandomAddedTime()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BanwaveHandlerFeature.class, "sendNotification", "getSendNotification()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Disabled", "Pause & Disconnect temporarily", "Stop & Disconnect"};
      actionDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Banwave Action", null, strs, null, null, 52, null);
      CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(75, DurationUnit.MINUTES));
      cooldownTimer2.rewindByDuration(KotlinStdlib.durationZero());
      cooldownTimer = cooldownTimer2;
   }

   private void updateActionFast() {
      if (session != null) {
         BanwaveHandlerFeature.Session session2 = session;
         this.handleBreakState(
            new BanwaveHandlerFeature.BreakState(
               KotlinStdlib.instantPlus(System.INSTANCE.now(), sessionTimer.getRemainingDuration()),
               KotlinStdlib.durationInWholeSeconds(sessionTimer.getEffectiveDuration()),
               session2.getServerEntry(),
               session2.getMacro().getMacroName()
            )
         );
      }
   }

   public final CooldownTimer getCooldownTimer() {
      return cooldownTimer;
   }

   private boolean getSendNotification() {
      return (Boolean)sendNotificationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private Number getRandomAddedTime() {
      return (Number)randomAddedTimeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static void handleActionFeature(BanwaveHandlerFeature actionFeature, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      actionFeature.setAction(flag);
   }

   @Subscribe
   private void onPre(MinecraftTickEvent.Pre pre) {
      if (this.resolveBreakPhase() != BanwaveHandlerFeature.BreakPhase.Idle) {
         if (this.getAction() != 0 && this.hasAction()) {
            switch (this.resolveBreakPhase()) {
               case Idle:
                  break;
               case Waiting:
                  if (CooldownTimer.hasElapsedWithDefaults(sessionTimer, false, 1, null)) {
                     this.updateActionDirect();
                  }
                  break;
               case Disconnected:
                  SchedulerFeature.canSchedulerFeature(SchedulerFeature.INSTANCE, DurationKt.toDuration(1, DurationUnit.MINUTES), null, 2, null);
                  if (session.getMacro().isPaused()) {
                     if (CooldownTimer.hasElapsedWithDefaults(sessionTimer, false, 1, null)) {
                        handleActionFeature(this, false, 1, null);
                     }
                  } else {
                     this.updateActionNow();
                  }
                  break;
               case Returning:
                  SchedulerFeature.canSchedulerFeature(SchedulerFeature.INSTANCE, DurationKt.toDuration(1, DurationUnit.MINUTES), null, 2, null);
                  if (!session.getMacro().isPaused()) {
                     this.updateActionNow();
                  }
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         } else {
            this.updateActionNow();
         }
      }
   }

   private void handleActionAlt(long longVal) {
      if (KotlinStdlib.durationCompare(longVal, KotlinStdlib.durationZero()) > 0) {
         long remainingDuration = sessionTimer.getRemainingDuration();
         if (KotlinStdlib.durationCompare(remainingDuration, longVal) < 0) {
            CooldownTimer cooldownTimer2 = sessionTimer;
            cooldownTimer2.setBaseDuration(KotlinStdlib.durationPlus(cooldownTimer2.getBaseDuration(), KotlinStdlib.durationMinus(longVal, remainingDuration)));
         }

         if (this.resolveBreakPhase() == BanwaveHandlerFeature.BreakPhase.Disconnected) {
            this.updateActionFast();
         }
      }
   }

   @Subscribe
   private void onResumed(MacroLifecycleEvent.Resumed resumed) {
      if (!CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
         TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(15, ((kotlin.jvm.functions.Function0) BanwaveHandlerFeature::updateBanwave));
      }
   }

   private void handleBreakPhase(BanwaveHandlerFeature.BreakPhase breakPhase) {
      MutableState state = mutableState;
      state.setValue(breakPhase);
   }

   private Number getTemporaryDisconnectTime() {
      return (Number)temporaryDisconnectTimeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   public final void updateActionCached() {
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) BanwaveHandlerFeature::updateAction));
   }

   @Subscribe
   private void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
      if (this.getBreakState() != null && screenOpenEvent.getScreen() instanceof DisconnectedScreen) {
         screenOpenEvent.cancel();
         MinecraftAccessor.getInstance().gui.setScreen(BanwaveBreakScreen.INSTANCE);
      }
   }

   public static final class Session {
      public final SkyblockMacroBase macro;
      public final Instant startTime;
      public final ServerData serverEntry;

      public Session(SkyblockMacroBase macro2, Instant startTime2, ServerData serverEntry2) {
         this.macro = macro2;
         this.startTime = startTime2;
         this.serverEntry = serverEntry2;
      }

      public final SkyblockMacroBase getMacro() {
         return this.macro;
      }

      public final Instant getStartTime() {
         return this.startTime;
      }

      public final ServerData getServerEntry() {
         return this.serverEntry;
      }

      @Override
      public String toString() {
         ServerData serverEntry2 = this.serverEntry;
         Instant startTime2 = this.startTime;
         SkyblockMacroBase macro2 = this.macro;
         return "Session(macro=" + macro2 + ", startTime=" + startTime2 + ", serverEntry=" + serverEntry2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.macro.hashCode();
         idx = idx * 31 + this.startTime.hashCode();
         return idx * 31 + (this.serverEntry == null ? 0 : this.serverEntry.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BanwaveHandlerFeature.Session)) {
            return false;
         } else {
            BanwaveHandlerFeature.Session session2 = (BanwaveHandlerFeature.Session)other;
            if (!Objects.equals(this.macro, session2.macro)) {
               return false;
            } else {
               return (Objects.equals(this.startTime, session2.startTime)) && (Objects.equals(this.serverEntry, session2.serverEntry));
            }
         }
      }
   }

   public static enum BreakPhase {
      Idle,
      Waiting,
      Disconnected,
      Returning;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class BreakState {
      public final Instant endTime;
      public final long totalSeconds;
      public final ServerData serverEntry;
      public final String macroName;

      public final ServerData getServerEntry() {
         return this.serverEntry;
      }

      public final String getMacroName() {
         return this.macroName;
      }

      public BreakState(Instant endTime2, long totalSeconds2, ServerData serverEntry2, String macroName2) {
         this.endTime = endTime2;
         this.totalSeconds = totalSeconds2;
         this.serverEntry = serverEntry2;
         this.macroName = macroName2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BanwaveHandlerFeature.BreakState)) {
            return false;
         } else {
            BanwaveHandlerFeature.BreakState breakState = (BanwaveHandlerFeature.BreakState)other;
            if (!Objects.equals(this.endTime, breakState.endTime)) {
               return false;
            } else if (this.totalSeconds != breakState.totalSeconds) {
               return false;
            } else {
               return (Objects.equals(this.serverEntry, breakState.serverEntry)) && (Objects.equals(this.macroName, breakState.macroName));
            }
         }
      }

      @Override
      public String toString() {
         String macroName2 = this.macroName;
         ServerData serverEntry2 = this.serverEntry;
         long totalSeconds2 = this.totalSeconds;
         Instant endTime2 = this.endTime;
         return "BreakState(endTime=" + endTime2 + ", totalSeconds=" + totalSeconds2 + ", serverEntry=" + serverEntry2 + ", macroName=" + macroName2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.endTime.hashCode();
         idx = idx * 31 + Long.hashCode(this.totalSeconds);
         idx = idx * 31 + (this.serverEntry == null ? 0 : this.serverEntry.hashCode());
         return idx * 31 + this.macroName.hashCode();
      }

      public final Instant getEndTime() {
         return this.endTime;
      }

      public final long getTotalSeconds() {
         return this.totalSeconds;
      }
   }

   
}
