package zip.nebula.client.core;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.event.CancellableEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.InputEvents.KeyPressedEvent;
import zip.nebula.client.event.InputEvents.KeyStateEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.routes.engine.RunRouteAction;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.InputReleaseMode;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;
public abstract class MacroBase implements SettingsOwner {
   public static final MacroBase.Companion COMPANION;
   public final String macroName;
   public final ModuleBase parentModule;
   public final String description;
   public final long statsInterval;
   public final MacroStatsTracker sessionStats;
   public final List featureSettings;
   public final List eventSubscribers;
   public KeybindSetting toggleKeybind;
   public MacroInterruptType pauseReason;
   public boolean externallyPaused;
   public final boolean allowInputGuard;
   public final boolean registerFailsafes;
   public final boolean allowMovementKeys;
   public HealingPolicy activeRoute;
   public final List customFailsafes;
   public boolean lockHotbarSlot;
   public AreaRequirement overlayHud;
   public NamedSettingOption targetLocation;
   public MacroTravelSettings travelConfig;
   public final String defaultNoReturnReason;
   public MacroBase.ActiveTravelSession activeTravelSession;
   public final List ALWAYS_ALLOWED_KEYS;
   public final List MOVEMENT_KEYS;
   public final Set ALLOWED_COMMANDS;
   public static final int STABILITY_FLAGS;
   public static final LinkedList REGISTERED_MACROS;

   public static void returnBackAndContinueWithDefaults(MacroBase macroBase, MacroTravelTask macroTravelTask, Function0 action, Function1 callback, int idx, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: returnBackAndContinue");
      } else {
         if ((idx & 1) != 0) {
            macroTravelTask = macroBase.createReturnRoute();
         }

         if ((idx & 2) != 0) {
            action = null;
         }

         if ((idx & 4) != 0) {
            callback = null;
         }

         macroBase.returnBackAndContinue(macroTravelTask, action, callback);
      }
   }


   public boolean shouldAllowMovementKeys() {
      return this.allowMovementKeys;
   }

   public final boolean isExternallyPaused() {
      return this.externallyPaused;
   }

   public final void pause(MacroInterruptType macroInterruptType) {
      MacroInterruptType pauseReason2 = this.pauseReason;
      if (pauseReason2 != macroInterruptType) {
         if (pauseReason2 == null || macroInterruptType.getInputReleaseMode().compareTo(pauseReason2.getInputReleaseMode()) >= 0) {
            this.pauseReason = macroInterruptType;
            if (pauseReason2 == null) {
               NebulaChatLogger.logText(this.macroName, "Paused: " + macroInterruptType.name());
            } else {
               NebulaChatLogger.logText(this.macroName, "Pause " + pauseReason2.name() + " interrupted by " + macroInterruptType.name());
            }

            if (macroInterruptType.getInputReleaseMode() != InputReleaseMode.SOFT && (pauseReason2 == null || pauseReason2.getInputReleaseMode() == InputReleaseMode.SOFT)) {
               if (this.shouldRegisterFailsafes()) {
                  ClientEventBus.processPayload(this);
               }

               this.sessionStats.processTargetAlternate();
            }

            if (macroInterruptType.getInputReleaseMode() == InputReleaseMode.RELEASE_CLICKS) {
               InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
               InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
            }

            if (macroInterruptType.getInputReleaseMode() == InputReleaseMode.FULL) {
               InputController.INSTANCE.releaseAllInputs();
               MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
               if ((pauseReason2 != null ? pauseReason2.getInputReleaseMode() : null) != InputReleaseMode.FULL) {
                  this.onFullPause();
               }
            }

            if (pauseReason2 != null) {
               new MacroLifecycleEvent.PauseChanged(this, pauseReason2, macroInterruptType).postEvent();
            }
         }
      }
   }

   public static final Unit handleTravelTaskFailure(MacroBase.ActiveTravelSession activeTravelSession2, MacroBase macroBase, MacroTravelTask macroTravelTask, String str) {
      finishTravelOnMainThread(macroBase, activeTravelSession2, macroTravelTask, ((kotlin.jvm.functions.Function0) () -> MacroBase.invokeSessionFailure(activeTravelSession2, str)));
      return Unit.INSTANCE;
   }

   private void beginTravelSession(MacroBase.ActiveTravelSession activeTravelSession2, MacroTravelTask macroTravelTask) {
      if (this.activeTravelSession != null) {
         MacroTravelTask currentTask = this.activeTravelSession.getCurrentTask();
         if (currentTask != null) {
            MacroTravelTask macroTravelTask2 = currentTask;
            currentTask = macroTravelTask2 != macroTravelTask ? macroTravelTask2 : null;
            if ((macroTravelTask2 != macroTravelTask ? macroTravelTask2 : null) != null) {
               currentTask.cancel();
            }
         }
      }

      this.activeTravelSession = activeTravelSession2;
      activeTravelSession2.setCurrentTask(macroTravelTask);
      TickSchedulerUtils.waitUntil(
         TickScheduler.COMPANION.getPreTickScheduler(),
         ((kotlin.jvm.functions.Function0) () -> MacroBase.isServerLoadedForTravel(this, activeTravelSession2, macroTravelTask)),
         DurationKt.toDuration(10, DurationUnit.SECONDS),
         ((kotlin.jvm.functions.Function0) () -> MacroBase.handleServerLoadTimeout(activeTravelSession2, this, macroTravelTask)),
         ((kotlin.jvm.functions.Function0) () -> MacroBase.launchTravelTask(macroTravelTask, this, activeTravelSession2))
      );
   }

   public static final Unit handleReturnSuccess(MacroBase macroBase, Function0 action) {
      NebulaChatLogger.processTextAlternate(macroBase.macroName, "Successfully returned!");
      macroBase.onReturned();
      macroBase.unpause(MacroInterruptType.TRAVEL);
      if (action != null) {
         action.invoke();
      }

      return Unit.INSTANCE;
   }

   private void guardInputKey(Key key, CancellableEvent cancellableEvent) {
      if (!NebulaRuntime.isPayload(key, this.ALWAYS_ALLOWED_KEYS) && !InputController.INSTANCE.getMappingsForKey(key).isEmpty()) {
         Sequence sequence = SequencesKt.flatMapIterable(
            SequencesKt.flatMapIterable(
               SequencesKt.map(CollectionsKt.asSequence(ModuleRegistry.INSTANCE.getREGISTERED_MODULES()), ((kotlin.jvm.functions.Function1) moduleBase -> MacroBase.getModuleConfig((ModuleBase) moduleBase))),
               ((kotlin.jvm.functions.Function1) configManager -> MacroBase.getConfigCategories((ConfigManager) configManager))
            ),
            ((kotlin.jvm.functions.Function1) settingCategory -> MacroBase.getCategorySettings((SettingCategory) settingCategory))
         );
         sequence = SequencesKt.filter(sequence, MacroBase.KeybindSettingPredicate.INSTANCE);
         Iterator it = sequence.iterator();

         boolean matched;
         matched = false;
         while (it.hasNext()) {
               Object obj = it.next();
               KeybindSetting keybindSetting = (KeybindSetting)obj;
               if (!Keybind.invokeWithDefaults((Keybind)keybindSetting.getValue(), key, 0, 2, null)) {
                  continue;
               }

               matched = true;
               break;
            }

         if (!matched && (!FreeCamFeature.INSTANCE.isENABLED() || !NebulaRuntime.isPayload(key, this.MOVEMENT_KEYS))) {
            cancellableEvent.cancel();
            return;
         }
      }
   }

   public final MacroStatsTracker getSessionStats() {
      return this.sessionStats;
   }

   public final void setExternallyPaused(boolean externallyPaused2) {
      this.externallyPaused = externallyPaused2;
   }

   public List getEventSubscribers() {
      return this.eventSubscribers;
   }

   public List getBaseEventSubscribers() {
      return this.eventSubscribers;
   }

   public boolean shouldRegisterFailsafes() {
      return this.registerFailsafes;
   }

   public final void unpause(MacroInterruptType macroInterruptType) {
      if (this.pauseReason != null) {
         MacroInterruptType pauseReason2 = this.pauseReason;
         if (macroInterruptType == pauseReason2) {
            if (!this.isTravelling()) {
               this.pauseReason = null;
               NebulaChatLogger.logText(this.macroName, "Unpaused: " + pauseReason2.name());
               if (pauseReason2.getInputReleaseMode() != InputReleaseMode.SOFT) {
                  if (this.shouldRegisterFailsafes()) {
                     ClientEventBus.processPayloadPrimary(this);
                  }

                  if (pauseReason2.getInputReleaseMode() == InputReleaseMode.FULL) {
                     MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
                  }

                  this.sessionStats.applyEnabled(false);
               }
            }
         }
      }
   }

   public void onFullPause() {
   }

   protected final void stopNavigationAndInputs() {
      InputController.INSTANCE.releaseAllInputs();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
   }

   private static final void finishTravelOnMainThread(MacroBase macroBase, MacroBase.ActiveTravelSession activeTravelSession2, MacroTravelTask macroTravelTask, Function0 action) {
      if (macroBase.activeTravelSession == activeTravelSession2 && activeTravelSession2.getCurrentTask() == macroTravelTask && !activeTravelSession2.isFinished()) {
         activeTravelSession2.setFinished(true);
         TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, ((kotlin.jvm.functions.Function0) () -> MacroBase.runTravelCompletionCallback(macroBase, activeTravelSession2, action)));
      }
   }

   public final String getDescription() {
      return this.description;
   }

   public final long getStatsInterval() {
      return this.statsInterval;
   }

   public final void setPauseReason(MacroInterruptType pauseReason2) {
      this.pauseReason = pauseReason2;
   }

   public boolean onFailsafeResume() {
      return true;
   }

   private static final boolean isTravelSessionStale(MacroBase macroBase, MacroBase.ActiveTravelSession activeTravelSession2, MacroTravelTask macroTravelTask) {
      return macroBase.activeTravelSession != activeTravelSession2 || activeTravelSession2.getCurrentTask() != macroTravelTask;
   }

   public static final Unit handleReturnFailure(MacroBase macroBase, Function1 callback, String str) {
      NebulaChatLogger.processTextSecondary(macroBase.macroName, "Failed to return: " + str);
      if (callback != null) {
         callback.invoke(str);
      } else {
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.ERROR);
      }

      return Unit.INSTANCE;
   }

   public void resetTransientState() {
   }

   public MacroTravelTask createReturnRoute() {
      NamedSettingOption targetLocation2 = this.getTargetLocation();
      RunRouteAction runRouteAction;
      if (targetLocation2 != null) {
         NamedSettingOption namedSettingOption = targetLocation2;
         runRouteAction = new RunRouteAction(namedSettingOption);
      } else {
         runRouteAction = null;
      }

      return runRouteAction;
   }

   public static final Unit invokeSessionFailure(MacroBase.ActiveTravelSession activeTravelSession2, String str) {
      activeTravelSession2.getOnFailure().invoke(str);
      return Unit.INSTANCE;
   }

   public final void cancelTravel() {
      if (this.activeTravelSession != null) {
         MacroBase.ActiveTravelSession activeTravelSession2 = this.activeTravelSession;
         this.activeTravelSession = null;
         MacroTravelTask currentTask = activeTravelSession2.getCurrentTask();
         if (currentTask != null) {
            currentTask.cancel();
         }
      }
   }

   public static final Unit runTravelCompletionCallback(MacroBase macroBase, MacroBase.ActiveTravelSession activeTravelSession2, Function0 action) {
      if (macroBase.activeTravelSession == activeTravelSession2 && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), macroBase)) {
         macroBase.activeTravelSession = null;
         action.invoke();
         return Unit.INSTANCE;
      } else {
         return Unit.INSTANCE;
      }
   }

   public final void startTravel(MacroTravelTask macroTravelTask, Function0 action, Function1 callback) {
      this.beginTravelSession(new MacroBase.ActiveTravelSession(action, callback), macroTravelTask);
   }

   public static final Unit launchTravelTask(MacroTravelTask macroTravelTask, MacroBase macroBase, MacroBase.ActiveTravelSession activeTravelSession2) {
      if (!isTravelSessionStale(macroBase, activeTravelSession2, macroTravelTask)) {
         macroTravelTask.start(
            ((kotlin.jvm.functions.Function0) () -> MacroBase.handleTravelTaskSuccess(activeTravelSession2, macroBase, macroTravelTask)), ((kotlin.jvm.functions.Function1) str -> MacroBase.handleTravelTaskFailure(activeTravelSession2, macroBase, macroTravelTask, (java.lang.String) str))
         );
      }

      return Unit.INSTANCE;
   }

   public final void completeTravel() {
      if (this.activeTravelSession != null) {
         MacroBase.ActiveTravelSession activeTravelSession2 = this.activeTravelSession;
         this.cancelTravel();
         activeTravelSession2.getOnSuccess().invoke();
      }
   }

   public AreaRequirement getOverlayHud() {
      return this.overlayHud;
   }

   public boolean isBusy() {
      return true;
   }

   public final boolean canReturnBack() {
      return this.getEffectiveNoReturnReason() == null;
   }

   public static final Iterable getConfigCategories(ConfigManager configManager) {
      return configManager.getCategories();
   }

   public final MacroInterruptType getPauseReason() {
      return this.pauseReason;
   }


   public static final Iterable getCategorySettings(SettingCategory settingCategory) {
      return settingCategory.getSettings();
   }

   public static final Unit handleTravelTaskSuccess(MacroBase.ActiveTravelSession activeTravelSession2, MacroBase macroBase, MacroTravelTask macroTravelTask) {
      finishTravelOnMainThread(macroBase, activeTravelSession2, macroTravelTask, activeTravelSession2.getOnSuccess());
      return Unit.INSTANCE;
   }

   public abstract void onDisable();

   public static final LinkedList getREGISTERED_MACROS() {
      return REGISTERED_MACROS;
   }

   public String getNoReturnReason() {
      return this.defaultNoReturnReason;
   }

   public void clearRuntimeState() {
   }

   public static final boolean isServerLoadedForTravel(MacroBase macroBase, MacroBase.ActiveTravelSession activeTravelSession2, MacroTravelTask macroTravelTask) {
      return isTravelSessionStale(macroBase, activeTravelSession2, macroTravelTask) || SkyBlockProfileTracker.INSTANCE.isAltActive() && SkyBlockProfileTracker.INSTANCE.isFallbackActive();
   }

   public static final Set getAllowedCommands(MacroBase macroBase) {
      return macroBase.ALLOWED_COMMANDS;
   }

   public List getCustomFailsafes() {
      return this.customFailsafes;
   }

   public boolean shouldReturnBack() {
      return this.allowInputGuard;
   }

   public final boolean isPausedOrTravelling() {
      return this.isTravelling() || this.externallyPaused || ((this.pauseReason != null) && (this.pauseReason.isEnabled()));
   }

   public void onReturned() {
   }

   public final void returnOrStop(String str) {
      String effectiveNoReturnReason = this.getEffectiveNoReturnReason();
      if (effectiveNoReturnReason != null) {
         String text = effectiveNoReturnReason;
         NebulaChatLogger.processTextSecondary(this.macroName, str + " " + text);
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
      } else {
         returnBackAndContinueWithDefaults(this, null, null, null, 7, null);
      }
   }

   public KeybindSetting getToggleKeybind() {
      return this.toggleKeybind;
   }

   public abstract boolean onEnable();

   @Subscribe
   public final void onMacroBaseTickStart(ClientTickEvent.Start start) {
      this.sessionStats.processTarget();
   }

   public static final Unit handleServerLoadTimeout(MacroBase.ActiveTravelSession activeTravelSession2, MacroBase macroBase, MacroTravelTask macroTravelTask) {
      finishTravelOnMainThread(macroBase, activeTravelSession2, macroTravelTask, ((kotlin.jvm.functions.Function0) () -> MacroBase.reportServerNotLoaded(activeTravelSession2)));
      return Unit.INSTANCE;
   }

   public static final Unit reportServerNotLoaded(MacroBase.ActiveTravelSession activeTravelSession2) {
      activeTravelSession2.getOnFailure().invoke("The server didn't load");
      return Unit.INSTANCE;
   }

   public final boolean isTravelling() {
      return this.activeTravelSession != null;
   }

   public final boolean isPaused() {
      return this.pauseReason != null;
   }

   public NamedSettingOption getTargetLocation() {
      return this.targetLocation;
   }

   public final void abortTravelSilently() {
      if (this.activeTravelSession != null) {
         MacroBase.ActiveTravelSession activeTravelSession2 = this.activeTravelSession;
         MacroTravelTask currentTask = activeTravelSession2.getCurrentTask();
         if (currentTask != null) {
            MacroTravelTask macroTravelTask = currentTask;
            activeTravelSession2.setCurrentTask(null);
            macroTravelTask.cancel();
         }
      }
   }

   public final String getMacroName() {
      return this.macroName;
   }

   public final ModuleBase getParentModule() {
      return this.parentModule;
   }

   public static final void invokeGuardInputKey(MacroBase macroBase, Key key, CancellableEvent cancellableEvent) {
      macroBase.guardInputKey(key, cancellableEvent);
   }

   public final String getEffectiveNoReturnReason() {
      return this.createReturnRoute() == null ? this.getNoReturnReason() : null;
   }

   public boolean isInCriticalAction() {
      return this.lockHotbarSlot;
   }

   @Override
   public List getFeatureSettings() {
      return this.featureSettings;
   }

   public final void returnBackAndContinue(MacroTravelTask macroTravelTask, Function0 action, Function1 callback) {
      this.pause(MacroInterruptType.TRAVEL);
      MacroBase.ActiveTravelSession activeTravelSession2;
      if (this.activeTravelSession != null) {
         MacroBase.ActiveTravelSession activeTravelSession3 = this.activeTravelSession;
         activeTravelSession2 = action == null && callback == null ? activeTravelSession3 : null;
      } else {
         activeTravelSession2 = null;
      }

      MacroBase.ActiveTravelSession activeTravelSession4 = activeTravelSession2;
      if (activeTravelSession4 == null && !this.onFailsafeResume()) {
         this.unpause(MacroInterruptType.TRAVEL);
         if (action != null) {
            action.invoke();
         }
      } else {
         activeTravelSession2 = activeTravelSession4;
         if (activeTravelSession4 == null) {
            activeTravelSession2 = new MacroBase.ActiveTravelSession(((kotlin.jvm.functions.Function0) () -> MacroBase.handleReturnSuccess(this, action)), ((kotlin.jvm.functions.Function1) str -> MacroBase.handleReturnFailure(this, callback, (java.lang.String) str)));
         }

         MacroBase.ActiveTravelSession activeTravelSession5 = activeTravelSession2;
         if (macroTravelTask == null) {
            this.cancelTravel();
            String effectiveNoReturnReason = this.getEffectiveNoReturnReason();
            if (effectiveNoReturnReason == null) {
               effectiveNoReturnReason = "No way to return configured";
            }

            String text = effectiveNoReturnReason;
            if (activeTravelSession4 == null && callback == null) {
               NebulaChatLogger.processTextSecondary(this.macroName, "Can't return. " + text);
               MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
            } else {
               activeTravelSession5.getOnFailure().invoke(text);
            }
         } else {
            NebulaChatLogger.processText(this.macroName, "Returning back");
            this.beginTravelSession(activeTravelSession5, macroTravelTask);
         }
      }
   }

   public static final ConfigManager getModuleConfig(ModuleBase moduleBase) {
      return moduleBase.getConfigManager();
   }

   public MacroBase(String str, ModuleBase moduleBase, String str2, long longVal, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         str2 = "";
      }

      if ((idx & 8) != 0) {
         longVal = DurationKt.toDuration(5, DurationUnit.MINUTES);
      }

      this(str, moduleBase, str2, longVal, null);
   }

   public MacroBase(String macroName2, ModuleBase parentModule2, String description2, long statsInterval2) {
      super();
      this.macroName = macroName2;
      this.parentModule = parentModule2;
      this.description = description2;
      this.statsInterval = statsInterval2;
      this.sessionStats = new MacroStatsTracker(this.statsInterval, null);
      this.featureSettings = CollectionsKt.emptyList();
      this.eventSubscribers = CollectionsKt.listOf(new MacroBase.InputGuardListener(this));
      this.allowInputGuard = true;
      this.registerFailsafes = true;
      this.allowMovementKeys = true;
      this.customFailsafes = CollectionsKt.emptyList();
      this.defaultNoReturnReason = "The " + this.macroName + " can't travel there on its own.";
      Key[] keys = new Key[]{
         InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyChat),
         InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyCommand),
         InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyScreenshot),
         InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyTogglePerspective),
         InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyPlayerList),
         InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyFullscreen)
      };
      this.ALWAYS_ALLOWED_KEYS = CollectionsKt.listOf(keys);
      keys = new Key[]{
         InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyUp),
         InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyDown),
         InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyLeft),
         InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyRight),
         InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyJump),
         InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyShift)
      };
      this.MOVEMENT_KEYS = CollectionsKt.listOf(keys);
      String[] strs = new String[]{
         "chat", "ac", "cc", "party", "p", "pc", "pl", "guild", "g", "gc", "gl", "friend", "f", "fl", "msg", "w", "r", "n", "nebula", "nebulaclient"
      };
      this.ALLOWED_COMMANDS = SetsKt.setOf(strs);
   }

   public MacroBase(String str, ModuleBase moduleBase, String str2, long longVal, DefaultConstructorMarker defaultMarker) {
      this(str, moduleBase, str2, longVal);
   }

   static {

      COMPANION = new MacroBase.Companion(null);
      STABILITY_FLAGS = 8;
      REGISTERED_MACROS = new LinkedList();
   }

   public MacroTravelSettings getTravelConfig() {
      return this.travelConfig;
   }

   public HealingPolicy getActiveRoute() {
      return this.activeRoute;
   }

   public static final class KeybindSettingPredicate implements Function1 {
      public static final MacroBase.KeybindSettingPredicate INSTANCE = new MacroBase.KeybindSettingPredicate();

      public final Boolean isKeybindSetting(Object obj) {
         return obj instanceof KeybindSetting;
      }

      @Override
      public Object invoke(Object obj) {
         return this.isKeybindSetting(obj);
      }
   }

   public static final class ActiveTravelSession {
      public final Function0 onSuccess;
      public final Function1 onFailure;
      public MacroTravelTask currentTask;
      public boolean finished;

      public ActiveTravelSession(Function0 onSuccess2, Function1 onFailure2) {
         this.onSuccess = onSuccess2;
         this.onFailure = onFailure2;
      }

      public final Function0 getOnSuccess() {
         return this.onSuccess;
      }

      public final Function1 getOnFailure() {
         return this.onFailure;
      }

      public final MacroTravelTask getCurrentTask() {
         return this.currentTask;
      }

      public final void setCurrentTask(MacroTravelTask currentTask2) {
         this.currentTask = currentTask2;
      }

      public final boolean isFinished() {
         return this.finished;
      }

      public final void setFinished(boolean finished2) {
         this.finished = finished2;
      }
   }

   public final class InputGuardListener {
      public final MacroBase this$0;

      @Subscribe
      public final void onKeyPressedEvent(KeyPressedEvent keyPressedEvent) {
         MacroBase.invokeGuardInputKey(this.this$0, keyPressedEvent.getKey(), keyPressedEvent);
      }

      @Subscribe
      public final void onKeyStateEvent(KeyStateEvent keyStateEvent) {
         if (keyStateEvent.isState()) {
            MacroBase.invokeGuardInputKey(this.this$0, keyStateEvent.getKey(), keyStateEvent);
         }
      }

      @Subscribe
      public final void onChatSend(ChatEvent.ChatSend chatSend) {
         if (chatSend.getMessage().startsWith("/")
            && !MacroBase.getAllowedCommands(this.this$0)
               .contains(KotlinStringUtils.substringBefore(StringsKt.removePrefix(chatSend.getMessage(), "/"), " "))) {
            chatSend.cancel();
            NebulaChatLogger.processTextPrimary(this.this$0.getMacroName(), "Macro is currently running!");
         }
      }

      @Subscribe
      public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
         String str = NebulaRuntime.parseTextSecondary(inventoryOpened.getInventory().getText());
         if (str.endsWith("'s Profile")
            || str.endsWith("' Profile")
            || str.startsWith("Chocolate")
               && str.endsWith("Egg")
            || str.startsWith("You      ")) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         }
      }

      public InputGuardListener(MacroBase this0) {
         this.this$0 = this0;
      }
   }

   public static final class Companion {
      public final void registerMacros(Collection collection) {
         MacroBase.getREGISTERED_MACROS().addAll(collection);
      }

      public final List getRegisteredMacros() {
         return MacroBase.getREGISTERED_MACROS();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }
   }
}
