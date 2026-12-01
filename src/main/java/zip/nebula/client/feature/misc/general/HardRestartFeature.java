package zip.nebula.client.feature.misc.general;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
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
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.MiscModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.area.HypixelServerDetector;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.MouseMovementSimulator;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class HardRestartFeature implements FeatureBase {
   public static final HardRestartFeature INSTANCE = new HardRestartFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);
   public static final SettingCategory hardRestartCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiscModule.INSTANCE.getConfigManager(), "Hard Restart", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Enable Hard Restart",
      "Restart macros that stop because of an error: warp out and travel back to where the macro works.",
      null,
      ((kotlin.jvm.functions.Function1) boolVal -> HardRestartFeature.handleHardRestartNow(((java.lang.Boolean) boolVal).booleanValue())),
      8,
      null
   );
   public static final BannerSetting component = FeatureBase.decoratorSettingWithDefaults(
      INSTANCE,
      "NOT RECOMMENDED",
      "HARD RESTART IS NOT RECOMMENDED. If a macro stops, REPORT THE BUG TO THE DEVELOPERS so it can be fixed. Enable this only as an ABSOLUTE LAST RESORT if you fully understand the risks, intend to run completely unattended, and cannot use remote control through the website or discord bot.",
      BannerSetting.BannerLevel.ERROR,
      null,
      null,
      null,
      56,
      null
   );
   public static HardRestartFeature.Recovery recovery;
   public static boolean active;

   private void handleRecovery(HardRestartFeature.Recovery recovery2) {
      if (recovery == recovery2) {
         AreaRequirement overlayHud = recovery2.getMacro().getOverlayHud();
         if (overlayHud != null ? (Boolean)overlayHud.getPredicate().invoke() : true) {
            this.handleRecoveryPass(recovery2);
         } else {
            this.handleRecoveryStep(recovery2);
         }
      }
   }

   public static final Unit handleRecoveryNow(HardRestartFeature.Recovery recovery2) {
      INSTANCE.handleRecoveryNext(recovery2);
      return Unit.INSTANCE;
   }

   public static final void handleRecoverySafe(HardRestartFeature.Recovery recovery2) {
      INSTANCE.handleRecoveryInternal(recovery2);
   }

   public static final Unit handleRecoveryDirect(HardRestartFeature.Recovery recovery2) {
      INSTANCE.handleRecoveryStep(recovery2);
      return Unit.INSTANCE;
   }

   public static final Unit handleRecoveryFast(HardRestartFeature.Recovery recovery2) {
      INSTANCE.handleRecoveryInternal(recovery2);
      return Unit.INSTANCE;
   }

   public static final Unit handleRecoveryCached(HardRestartFeature.Recovery recovery2) {
      INSTANCE.handleRecoveryNext(recovery2);
      return Unit.INSTANCE;
   }

   public static final void handleRecoveryActive(HardRestartFeature.Recovery recovery2) {
      TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, ((kotlin.jvm.functions.Function0) () -> HardRestartFeature.handleRecoveryDirect(recovery2)));
   }

   private void handleHardRestart(boolean flag) {
      if (recovery != null) {
         HardRestartFeature.Recovery recovery2 = recovery;
         recovery = null;
         recovery2.getMacro().cancelTravel();
         if (flag && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), recovery2.getMacro())) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(recovery2.getMacro(), MacroLifecycleManager.Mode.HARD_RESTART);
         }

         RouteExecutor.INSTANCE.stopTask();
      }
   }


   private void handleRecoveryNext(HardRestartFeature.Recovery recovery2) {
      if (recovery == recovery2) {
         if (MacroLifecycleManager.INSTANCE.hasState()) {
            recovery = null;
         } else {
            int attempt = recovery2.getAttempt();
            recovery2.setAttempt(attempt + 1);
            NebulaChatLogger.processText("Hard Restart", "Restarting " + recovery2.getMacro().getMacroName() + " (attempt " + recovery2.getAttempt() + "/3).");
            if (MinecraftAccessor.getLevel() == null) {
               TickScheduler postTickScheduler = TickScheduler.COMPANION.getPostTickScheduler();
               ServerData currentServer = MinecraftAccessor.getInstance().getCurrentServer();
               if (currentServer == null) {
                  currentServer = HypixelServerDetector.INSTANCE.getHypixel();
               }

               HypixelServerDetector.INSTANCE.processTarget(postTickScheduler, currentServer, TIMEOUT_DURATION, ((kotlin.jvm.functions.Function0) () -> HardRestartFeature.handleRecoveryFast(recovery2)), ((kotlin.jvm.functions.Function0) () -> HardRestartFeature.handleRecoveryLocal(recovery2)));
            } else {
               this.handleRecovery(recovery2);
            }
         }
      }
   }


   public static final Unit handleRecovery(HardRestartFeature.Recovery recovery2, String str) {
      TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, ((kotlin.jvm.functions.Function0) () -> HardRestartFeature.handleRecoveryHelper(recovery2)));
      return Unit.INSTANCE;
   }



   public static void handleHardRestartFeature(HardRestartFeature hardRestartFeature, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      hardRestartFeature.handleHardRestart(flag);
   }

   public static final Unit handleRecoveryFallback(HardRestartFeature.Recovery recovery2) {
      INSTANCE.handleHardRestartAlt(recovery2);
      return Unit.INSTANCE;
   }

   private void handleHardRestartAlt(HardRestartFeature.Recovery recovery2) {
      if (recovery == recovery2) {
         NebulaChatLogger.processText("Hard Restart", recovery2.getMacro().getMacroName() + " restarted successfully.");
         recovery = null;
      }
   }

   private void handleRecoveryInternal(HardRestartFeature.Recovery recovery2) {
      if (recovery == recovery2) {
         if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), recovery2.getMacro())) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(recovery2.getMacro(), MacroLifecycleManager.Mode.HARD_RESTART);
         }

         if (recovery2.getAttempt() < 3) {
            NebulaChatLogger.processTextPrimary("Hard Restart", "Hard restart attempt " + recovery2.getAttempt() + " failed. Retrying.");
            HardRestartFeature.Recovery recovery3 = HardRestartFeature.Recovery.copyWithDefaults(recovery2, null, 0, 3, null);
            recovery = recovery3;
            TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, ((kotlin.jvm.functions.Function0) () -> HardRestartFeature.handleRecoveryNow(recovery3)));
         } else {
            String str = recovery2.getMacro().getMacroName() + " macro got disabled because of an error and couldn't be restarted after 3 attempts.";
            NebulaChatLogger.processTextSecondary("Hard Restart", str);
            recovery = null;
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level != null) {
               level.disconnect(NebulaChatLogger.resolveLabelComponent(str));
            }
         }
      }
   }


   public static final Unit handleRecoveryLocal(HardRestartFeature.Recovery recovery2) {
      INSTANCE.handleRecovery(recovery2);
      return Unit.INSTANCE;
   }

   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      HardRestartFeature.Recovery recovery2 = recovery;
      if (!Objects.equals(recovery2 != null ? recovery2.getMacro() : null, stopped.getMacro())) {
         if (this.getEnabled() && stopped.getStopReason() == MacroLifecycleManager.Mode.ERROR) {
            MacroBase macro = stopped.getMacro();
            String effectiveNoReturnReason = macro.getEffectiveNoReturnReason();
            if (effectiveNoReturnReason != null) {
               NebulaChatLogger.processTextPrimary("Hard Restart", "Can't restart " + macro.getMacroName() + ". " + effectiveNoReturnReason);
            } else {
               HardRestartFeature.Recovery recovery3 = new HardRestartFeature.Recovery(macro);
               recovery = recovery3;
               NebulaChatLogger.processTextPrimary("Hard Restart", macro.getMacroName() + " stopped because of an error. Starting hard restart.");
               TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, ((kotlin.jvm.functions.Function0) () -> HardRestartFeature.handleRecoveryCached(recovery3)));
            }
         }
      } else {
         if (stopped.getStopReason() == MacroLifecycleManager.Mode.USER || stopped.getStopReason() == MacroLifecycleManager.Mode.AUTOMATION) {
            this.handleHardRestart(false);
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return hardRestartCategory;
   }









   @Subscribe
   private void onStarting(MacroLifecycleEvent.Starting starting) {
      if (!active) {
         handleHardRestartFeature(this, false, 1, null);
      }
   }



   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(HardRestartFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(HardRestartFeature.class, "warning", "getWarning()Lkotlin/Unit;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final Unit handleRecoveryHelper(HardRestartFeature.Recovery recovery2) {
      INSTANCE.handleRecoveryInternal(recovery2);
      return Unit.INSTANCE;
   }

   private void handleRecoveryStep(HardRestartFeature.Recovery recovery2) {
      if (recovery == recovery2) {
         if (MacroLifecycleManager.INSTANCE.hasState()) {
            recovery = null;
         } else {
            active = true;

            try {
               MacroLifecycleManager.INSTANCE
                  .startMacroWithContext(
                     recovery2.getMacro(),
                     new HardRestartRequest(RestartTriggerSource.AUTOMATION, true, ((kotlin.jvm.functions.Function0) () -> HardRestartFeature.handleRecoveryFallback(recovery2)), ((kotlin.jvm.functions.Function1) str -> HardRestartFeature.handleRecovery(recovery2, (java.lang.String) str)))
                  );
            } finally {
               active = false;
            }
         }
      }
   }

   private void handleRecoveryPass(HardRestartFeature.Recovery recovery2) {
      SkyBlockProfileTracker.Stage stage = SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.PRIVATE_ISLAND ? SkyBlockProfileTracker.Stage.HUB : SkyBlockProfileTracker.Stage.PRIVATE_ISLAND;
      NamedSettingOption warpRoute = new WarpRoute("Hard Restart - " + stage.getSecondaryText(), stage.getAltText(), stage, CollectionsKt.emptyList());
      Runnable task = () -> HardRestartFeature.handleRecoveryActive(recovery2);
      Runnable task2 = () -> HardRestartFeature.handleRecoverySafe(recovery2);
      RouteExecutor.INSTANCE.processTarget(
         warpRoute, new RouteExecutor.RouteExecutorSettings(false, false, false, false, false, true, null, null, null, null, null, 0.0, task, task2, 4062, null)
      );
   }


   public static final Unit handleHardRestartNow(boolean flag) {
      if (!flag) {
         handleHardRestartFeature(INSTANCE, false, 1, null);
      }

      return Unit.INSTANCE;
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final class Recovery {
      public final MacroBase macro;
      public int attempt;

      public static HardRestartFeature.Recovery copyWithDefaults(HardRestartFeature.Recovery recovery2, MacroBase macroBase, int idx, int index, Object obj) {
         if ((index & 1) != 0) {
            macroBase = recovery2.macro;
         }

         if ((index & 2) != 0) {
            idx = recovery2.attempt;
         }

         return recovery2.resolveRecovery(macroBase, idx);
      }

      public final int getAttempt() {
         return this.attempt;
      }

      public Recovery(MacroBase macro2, int attempt2) {
         this.macro = macro2;
         this.attempt = attempt2;
      }

      public Recovery(MacroBase macroBase, int idx, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 2) != 0) {
            idx = 0;
         }

         this(macroBase, idx);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HardRestartFeature.Recovery)) {
            return false;
         } else {
            HardRestartFeature.Recovery recovery2 = (HardRestartFeature.Recovery)other;
            return (Objects.equals(this.macro, recovery2.macro)) && (this.attempt == recovery2.attempt);
         }
      }

      @Override
      public String toString() {
         return "Recovery(macro=" + this.macro + ", attempt=" + this.attempt + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.macro.hashCode();
         return idx * 31 + Integer.hashCode(this.attempt);
      }

      public final HardRestartFeature.Recovery resolveRecovery(MacroBase macroBase, int idx) {
         return new HardRestartFeature.Recovery(macroBase, idx);
      }

      public final MacroBase getMacro() {
         return this.macro;
      }

      public final void setAttempt(int attempt2) {
         this.attempt = attempt2;
      }
   
      public Recovery(MacroBase macroBase) {
         this(macroBase, 0, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
