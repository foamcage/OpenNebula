package zip.nebula.client.feature.failsafes.reaction;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.farming.macro.JacobsContestTracker;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.MiscModule;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class MacroBreaksFeature implements FeatureBase {
   public static final MacroBreaksFeature INSTANCE = new MacroBreaksFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory detectionMitigationCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiscModule.INSTANCE.getConfigManager(), "Detection Mitigation", null, 2, null);
   public static final ToggleSetting macroBreaksSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Random Macro Breaks", "Pauses macros for a random amount of time every few minutes to avoid detection", null, null, 24, null
   );
   public static final RangeSliderSetting breakCooldownSetting = FeatureBase.minMaxSettingWithDefaults(
      INSTANCE, 4, 8, "Break Cooldown", "Cooldown between breaks, in minutes", 1, 15, 0, null, null, 448, null
   );
   public static final RangeSliderSetting breakTimeSetting = FeatureBase.minMaxSettingWithDefaults(
      INSTANCE, 3, 6, "Break Time", "Time of breaks, in seconds", 1, 15, 0, null, null, 448, null
   );
   public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   public static Instant activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();





   private MinMaxValue getBreakCooldown() {
      return (MinMaxValue)breakCooldownSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return detectionMitigationCategory;
   }









   @Subscribe
   private void onResumed(MacroLifecycleEvent.Resumed resumed) {
      lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
      activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   }



   private boolean getMacroBreaks() {
      return (Boolean)macroBreaksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(MacroBreaksFeature.class, "macroBreaks", "getMacroBreaks()Z", 0),
         new PropertyReference1Impl(
            MacroBreaksFeature.class,
            "breakCooldown",
            "getBreakCooldown()Lzip/nebula/client/config/setting/MinMaxValue;",
            0
         ),
         new PropertyReference1Impl(
            MacroBreaksFeature.class, "breakTime", "getBreakTime()Lzip/nebula/client/config/setting/MinMaxValue;", 0
         )
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private MinMaxValue getBreakTime() {
      return (MinMaxValue)breakTimeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getMacroBreaks() && MacroLifecycleManager.INSTANCE.hasState()) {
         Instant instant = System.INSTANCE.now();
         if (lastTriggeredAt.compareTo(Instant.Companion.getDISTANT_PAST()) <= 0 && activeLastTriggeredAt.compareTo(Instant.Companion.getDISTANT_PAST()) <= 0) {
            lastTriggeredAt = KotlinStdlib.instantPlus(instant, DurationKt.toDuration(
                  this.getBreakCooldown().getMin() + Random.Default.nextDouble() * (this.getBreakCooldown().getMax() - this.getBreakCooldown().getMin()),
                  DurationUnit.MINUTES
               ));
         } else if (lastTriggeredAt.compareTo(Instant.Companion.getDISTANT_PAST()) > 0
            && instant.compareTo(lastTriggeredAt) > 0
            && !MacroLifecycleManager.INSTANCE.getActiveMacro().isPaused()
            && MacroLifecycleManager.INSTANCE.getActiveMacro().shouldReturnBack()
            && !JacobsContestTracker.INSTANCE.hasState()) {
            NebulaChatLogger.logText("Taking a short break");
            MacroLifecycleManager.INSTANCE.getActiveMacro().pause(MacroInterruptType.BREAK);
            lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
            activeLastTriggeredAt = KotlinStdlib.instantPlus(instant, DurationKt.toDuration(
                  this.getBreakTime().getMin() + Random.Default.nextDouble() * (this.getBreakTime().getMax() - this.getBreakTime().getMin()),
                  DurationUnit.SECONDS
               ));
         } else {
            label73: {
               if (activeLastTriggeredAt.compareTo(Instant.Companion.getDISTANT_PAST()) > 0) {
                  if (instant.compareTo(activeLastTriggeredAt) > 0) {
                     break label73;
                  }

                  LocalPlayer player = MinecraftAccessor.getPlayer();
                  if (player.getHealth() / player.getMaxHealth() < 0.5F) {
                     break label73;
                  }
               }

               return;
            }

            NebulaChatLogger.logText("Resuming macro after short break");
            MacroLifecycleManager.INSTANCE.getActiveMacro().unpause(MacroInterruptType.BREAK);
            activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
         }
      }
   }

   @Subscribe
   private void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == MacroInterruptType.BREAK) {
         NebulaChatLogger.logText("Break interrupted by " + pauseChanged.getNewReason().name() + ", treating it as finished");
         activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
      }
   }

}
