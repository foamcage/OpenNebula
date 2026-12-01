package zip.nebula.client.feature.foraging;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BeaconSolverFeature extends SubTaskBase implements FeatureBase {
   public static final BeaconSolverFeature INSTANCE = new BeaconSolverFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final long TIMESTAMP = DurationKt.toDuration(2, DurationUnit.MINUTES);
   public static final long TIMESTAMP_PRIMARY = DurationKt.toDuration(30, DurationUnit.SECONDS);
   public static final long TIMESTAMP_SECONDARY = DurationKt.toDuration(5, DurationUnit.MINUTES);
   public static final long TIMESTAMP_FALLBACK = DurationKt.toDuration(8, DurationUnit.SECONDS);
   public static final SettingCategory execute = ForagingMacroFeature.INSTANCE.getBeaconSolverCategory();
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Enable Beacon Solver",
      "Plays Tune Frequency for you when you open it at the Moonglade or Torrhus Beacon. While the Foraging Macro works on Galatea or in Torrhus Canyon, it also goes to the island's beacon every time it can be tuned, wins Tune Frequency and goes back to foraging, travelling the way the macro's Travel settings allow. That needs the Moonglade Beacon or Torrhus Beacon widget in your tab list (/tab), which says when the beacon is ready.",
      null,
      null,
      24,
      null
   );
   public static final RangeSliderSetting clickDelaySetting = FeatureBase.minMaxSettingWithDefaults(
      INSTANCE,
      250,
      400,
      "Click Delay",
      "How long to wait between clicks in the beacon's menus, in milliseconds. Resuming a signal doesn't wait, that click has to land as the reference steps.",
      100,
      1000,
      0,
      ((kotlin.jvm.functions.Function0) BeaconSolverFeature::isInactive),
      null,
      320,
      null
   );
   public static SkyblockBeaconLocation currentSkyblockBeaconLocation = SkyblockBeaconLocation.MOONGLADE;
   public static BeaconSolverFeature.TaskHolder taskHolder;
   public static BlockPos blockPos;
   public static Vec3 vec;
   public static int tickCounter;
   public static boolean enabled;
   public static boolean enabledPrimary;
   public static int tickCounterPrimary;
   public static Instant startedAt = Instant.Companion.getDISTANT_PAST();
   public static int tickCounterSecondary;
   public static boolean enabledSecondary;
   public static final CooldownTimer context = new CooldownTimer(KotlinStdlib.durationZero());
   public static BeaconSolverFeature.TravelOption currentTravelOption = BeaconSolverFeature.TravelOption.TRAVEL;

   public static final Unit onLabel(String str) {
      BeaconMenuOpener.INSTANCE.applyLabel(str, ((kotlin.jvm.functions.Function0) () -> BeaconSolverFeature.computeTimestamp((BeaconSolverFeature)(INSTANCE))));
      return Unit.INSTANCE;
   }

   private void updateState() {
      String labelAlt = currentSkyblockBeaconLocation.getLabelAlt();
      if (labelAlt != null && !StringsKt.equals(labelAlt, "AVAILABLE", true)) {
         this.handleBeaconSolver();
      } else if (KotlinStdlib.durationCompare(context.getElapsedDuration(), TIMESTAMP_FALLBACK) >= 0) {
         if (labelAlt == null && enabledPrimary) {
            this.handleBeaconSolver();
         } else {
            this.applyLabel("The " + currentSkyblockBeaconLocation.getLabel() + " still isn't tuned");
         }
      }
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!this.isRunning()) {
         this.updateStateFinal();
      } else {
         switch (currentTravelOption) {
            case TRAVEL:
            case CLOSER:
            case RETURN:
               break;
            case OPENING:
               if (KotlinStdlib.durationCompare(context.getElapsedDuration(), TIMESTAMP_PRIMARY) > 0) {
                  this.applyLabel("Couldn't open Tune Frequency");
               }
               break;
            case TUNING:
               this.updateStateInitial();
               break;
            case CHECK:
               this.updateState();
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   @Subscribe
   private void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (!this.isRunning()) {
         this.applyTravelOption(inventoryOpened);
      } else if (currentTravelOption == BeaconSolverFeature.TravelOption.OPENING
         || currentTravelOption == BeaconSolverFeature.TravelOption.TUNING
         || currentTravelOption == BeaconSolverFeature.TravelOption.CHECK) {
         if (BeaconTunerSolver.INSTANCE
            .canHandleLabel(
               inventoryOpened.getInventory().getText(),
               inventoryOpened.getInventory().getCount(),
               new BeaconTunerSolver.FunctionHolder(((kotlin.jvm.functions.Function0) () -> BeaconSolverFeature.computeTimestamp((BeaconSolverFeature)(this))), ((kotlin.jvm.functions.Function1) (_a0) -> { BeaconSolverFeature.processBeaconSolverFeature((BeaconSolverFeature)(this), ((Boolean) _a0).booleanValue()); return kotlin.Unit.INSTANCE; }), ((kotlin.jvm.functions.Function1) str -> BeaconSolverFeature.onLabelSecondary((java.lang.String) str)))
            )) {
            if (currentTravelOption != BeaconSolverFeature.TravelOption.TUNING) {
               this.handleBeaconSolver(BeaconSolverFeature.TravelOption.TUNING);
            }
         }
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         if (currentTravelOption == BeaconSolverFeature.TravelOption.TRAVEL
            || currentTravelOption == BeaconSolverFeature.TravelOption.CLOSER
            || currentTravelOption == BeaconSolverFeature.TravelOption.RETURN) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         }

         taskHolder = null;
         BeaconMenuOpener.INSTANCE.updateStateExtra();
         if (BeaconTunerSolver.INSTANCE.isEnabled()) {
            BeaconTunerSolver.INSTANCE.updateStatePrimary();
         } else if (currentTravelOption == BeaconSolverFeature.TravelOption.OPENING || currentTravelOption == BeaconSolverFeature.TravelOption.TUNING) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         }

         super.stopTask();
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfdead0} ({@code Java_zip_nebula_client_lllllllIllIllIlIlIIlIllIIIlIIlIllIIIIIllIIIIIIlIlllIIllllIlIIIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllllllIllIllIlIlIIlIllIIIlIIlIllIIIIIllIIIIIIlIlllIIllllIlIIIll}
    * @jniSymbol {@code IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII}
    */
   @Override
   public native void startTask(Object obj, Object obj2);

   private MinMaxValue getClickDelay() {
      return (MinMaxValue)clickDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private void applyLabel(String str) {
      tickCounterPrimary++;
      if (tickCounterPrimary >= 3) {
         startedAt = Instant.Companion.getDISTANT_FUTURE();
         NebulaChatLogger.processTextPrimary("Beacon Solver", str + ". That's 3 failed visits in a row, no more until the macro restarts.");
      } else {
         startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), TIMESTAMP);
         NebulaChatLogger.processTextPrimary(
            "Beacon Solver", str + ", trying again in " + KotlinReflectBridge.Duration_getInWholeMinutes_impl(TIMESTAMP) + " minutes."
         );
      }

      this.updateStatePrimary();
   }

   private void applyBlockPos(BlockPos pos) {
      enabled = true;
      this.handleBeaconSolver(BeaconSolverFeature.TravelOption.CLOSER);
      SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos);
      Vec3 vec2 = Vec3.atCenterOf(pos);
      Runnable task = BeaconSolverFeature::updateStateAux;
      PathfindingEngine.handlePathfindingEngineAlt(
         PathfindingEngine.INSTANCE,
         spatialTarget,
         null,
         new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> BeaconSolverFeature.onLabelExtra((java.lang.String) str)), 1.5, vec2, false),
         null,
         10,
         null
      );
   }

   private void updateStatePrimary() {
      BeaconMenuOpener.INSTANCE.updateStateExtra();
      BeaconTunerSolver.INSTANCE.updateStatePrimary();
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      this.handleBeaconSolver(BeaconSolverFeature.TravelOption.RETURN);
      Vec3 vec2 = vec;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (ForagingMacroFeature.INSTANCE.isReadyCached() && vec2 != null && player != null && !(player.position().distanceTo(vec2) <= 1.5)) {
         SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec2);
         MacroTravelSettings travelConfig = ForagingMacroFeature.INSTANCE.getTravelConfig();
         Runnable task = BeaconSolverFeature::updateStateCurrent;
         PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            travelConfig,
            new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> BeaconSolverFeature.onLabelPrimary((java.lang.String) str)), 1.5),
            null,
            8,
            null
         );
      } else {
         this.updateStateActive();
      }
   }

   private void updateStateSecondary() {
      if (blockPos == null) {
         this.applyLabel("Lost the beacon block");
      } else {
         BlockPos pos = blockPos;
         this.handleBeaconSolver(BeaconSolverFeature.TravelOption.OPENING);
         BeaconMenuOpener.INSTANCE
            .applyBlockPos(pos, "Tune Frequency", ((kotlin.jvm.functions.Function0) () -> BeaconSolverFeature.computeTimestamp((BeaconSolverFeature)(this))), enabled ? 3 : 1, ((kotlin.jvm.functions.Function1) str -> BeaconSolverFeature.onBlockPos(pos, (java.lang.String) str)));
      }
   }

   private void applyTravelOption(InventoryEvent.InventoryOpened inventoryOpened) {
      if (this.getEnabled() && Objects.equals(StringsKt.trim(inventoryOpened.getInventory().getText()).toString(), "Tune Frequency")) {
         BeaconTunerSolver.FunctionHolder functionHolder = new BeaconTunerSolver.FunctionHolder(
            ((kotlin.jvm.functions.Function0) () -> BeaconSolverFeature.computeTimestamp((BeaconSolverFeature)(this))), ((kotlin.jvm.functions.Function1) boolVal -> BeaconSolverFeature.resolveBeaconSolver(((java.lang.Boolean) boolVal).booleanValue())), ((kotlin.jvm.functions.Function1) str -> BeaconSolverFeature.onLabel((java.lang.String) str))
         );
         if (BeaconTunerSolver.INSTANCE.canHandleLabel(inventoryOpened.getInventory().getText(), inventoryOpened.getInventory().getCount(), functionHolder)) {
            NebulaChatLogger.processText("Beacon Solver", "Playing Tune Frequency");
         }
      }
   }


   public static final void updateStateFallback() {
      TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) BeaconSolverFeature::runCallback));
   }


   private void handleBeaconSolver() {
      tickCounterPrimary = 0;
      NebulaChatLogger.processText("Beacon Solver", "Tuned the " + currentSkyblockBeaconLocation.getLabel());
      this.updateStatePrimary();
   }


   public static final Unit onBlockPos(BlockPos pos, String str) {
      if (!INSTANCE.isRunning() || currentTravelOption != BeaconSolverFeature.TravelOption.OPENING) {
         return Unit.INSTANCE;
      } else if (enabled) {
         INSTANCE.applyLabel("Couldn't open Tune Frequency (" + str + ")");
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.logText("Beacon Solver", "Couldn't open Tune Frequency (" + str + "), walking closer");
         INSTANCE.applyBlockPos(pos);
         return Unit.INSTANCE;
      }
   }


   private void handleBeaconSolver(BeaconSolverFeature.TravelOption travelOption) {
      if (currentTravelOption != travelOption) {
         NebulaChatLogger.logText("Beacon Solver", currentTravelOption + " -> " + travelOption);
      }

      currentTravelOption = travelOption;
      context.reset();
   }

   public static final Unit onLabelPrimary(String str) {
      if (INSTANCE.isRunning() && currentTravelOption == BeaconSolverFeature.TravelOption.RETURN) {
         NebulaChatLogger.processTextPrimary("Beacon Solver", "Couldn't get back to where the macro was (" + str + ")");
         INSTANCE.updateStateActive();
      }

      return Unit.INSTANCE;
   }

   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }

   private void applyEnabled(boolean flag) {
      if (this.isRunning() && currentTravelOption == BeaconSolverFeature.TravelOption.TUNING) {
         enabledPrimary = flag;
         this.handleBeaconSolver(BeaconSolverFeature.TravelOption.CHECK);
      }
   }

   private void updateStateExtra() {
      this.handleBeaconSolver(BeaconSolverFeature.TravelOption.TRAVEL);
      BlockPos pos = blockPos;
      if (blockPos == null) {
         pos = currentSkyblockBeaconLocation.getBlockPosAlt();
      }

      BlockPos pos2 = pos;
      if (BeaconMenuOpener.INSTANCE.canHandleBlockPos(pos2)) {
         this.updateStateCached();
      } else {
         SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos2);
         MacroTravelSettings travelConfig = ForagingMacroFeature.INSTANCE.getTravelConfig();
         Vec3 vec2 = Vec3.atCenterOf(pos2);
         Runnable task = BeaconSolverFeature::updateStateAlt;
         PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            travelConfig,
            new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> BeaconSolverFeature.onLabelFallback((java.lang.String) str)), 3.0, vec2, false),
            null,
            8,
            null
         );
      }
   }

   public static final void processBeaconSolverFeature(BeaconSolverFeature beaconSolverFeature, boolean flag) {
      beaconSolverFeature.applyEnabled(flag);
   }


   public static final Unit onLabelSecondary(String str) {
      INSTANCE.updateStatePending();
      return Unit.INSTANCE;
   }

   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      tickCounterPrimary = 0;
      startedAt = Instant.Companion.getDISTANT_PAST();
      tickCounterSecondary = 0;
      enabledSecondary = false;
   }

   public static final Unit runCallback() {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() == ForagingMacroFeature.INSTANCE) {
         ForagingMacroFeature.INSTANCE.unpause(MacroInterruptType.BEACON);
      }

      return Unit.INSTANCE;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return execute;
   }



   public static final Unit onLabelFallback(String str) {
      if (INSTANCE.isRunning() && currentTravelOption == BeaconSolverFeature.TravelOption.TRAVEL) {
         INSTANCE.applyLabel("Couldn't get to the " + currentSkyblockBeaconLocation.getLabel() + " (" + str + ")");
      }

      return Unit.INSTANCE;
   }







   public static final void updateStateAux() {
      if (INSTANCE.isRunning() && currentTravelOption == BeaconSolverFeature.TravelOption.CLOSER) {
         INSTANCE.updateStateNext();
      }
   }



   public static final Unit resolveBeaconSolver(boolean flag) {
      NebulaChatLogger.logText("Beacon Solver", "Tune Frequency closed" + (flag ? " with the signal in time" : ""));
      return Unit.INSTANCE;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(BeaconSolverFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(
            BeaconSolverFeature.class, "clickDelay", "getClickDelay()Lzip/nebula/client/config/setting/MinMaxValue;", 0
         )
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfdead0}
    * JNI Export: {@code Java_zip_nebula_client_lllllllIllIllIlIlIIlIllIIIlIIlIllIIIIIllIIIIIIlIlllIIllllIlIIIll__00024obliqa}
    * Original Class: {@code zip/nebula/client/lllllllIllIllIlIlIIlIllIIIlIIlIllIIIIIllIIIIIIlIlllIIllllIlIIIll}
    */
   private static native void $obliqa();

   private void updateStateNext() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      this.updateStateSecondary();
   }

   private long getTimestamp() {
      return BeaconTunerSolver.INSTANCE.computeTimestamp(this.getClickDelay());
   }

   public static final void updateStateAlt() {
      if (INSTANCE.isRunning() && currentTravelOption == BeaconSolverFeature.TravelOption.TRAVEL) {
         INSTANCE.updateStateCached();
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfdead0} ({@code Java_zip_nebula_client_lllllllIllIllIlIlIIlIllIIIlIIlIllIIIIIllIIIIIIlIlllIIllllIlIIIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllllllIllIllIlIlIIlIllIIIlIIlIllIIIIIllIIIIIIlIlllIIllllIlIIIll}
    * @jniSymbol {@code IIIIIIlIIllIIIlIIIIlllIIllIllllIIllllIIlIlIlllIIIlIlllIIIlIIlllI}
    */
   public native void executeNativeSkyblockBeaconLocation(SkyblockBeaconLocation skyblockBeaconLocation, BeaconSolverFeature.TaskHolder taskHolder2);

   private void applySkyblockBeaconLocation(SkyblockBeaconLocation skyblockBeaconLocation) {
      if (!enabledSecondary && SkyBlockProfileTracker.INSTANCE.isFallbackActive()) {
         tickCounterSecondary++;
         if (tickCounterSecondary >= 200) {
            enabledSecondary = true;
            NebulaChatLogger.processTextPrimary(
               "Beacon Solver", "Add the " + skyblockBeaconLocation.getLabel() + " widget to your tab list (/tab), it says when the beacon can be tuned."
            );
            return;
         }
      }
   }

   public final String resolveTuningThe() {
      return this.isRunning() ? "Tuning the " + currentSkyblockBeaconLocation.getLabel() : null;
   }

   private void updateStateActive() {
      Runnable task = taskHolder != null ? taskHolder.getTask() : null;
      this.stopTask();
      if (task != null) {
         task.run();
      }
   }

   @Subscribe
   private void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == MacroInterruptType.BEACON) {
         this.stopIfRunning();
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (this.isRunning()) {
         this.updateStateActive();
      }
   }

   public static final long computeTimestamp(BeaconSolverFeature beaconSolverFeature) {
      return beaconSolverFeature.getTimestamp();
   }

   private void updateStateCached() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      BlockPos blockPos2 = currentSkyblockBeaconLocation.getBlockPos();
      if (blockPos2 == null) {
         this.applyLabel("No beacon block around the " + currentSkyblockBeaconLocation.getLabel() + "'s spot");
      } else {
         BlockPos pos = blockPos2;
         if (!Objects.equals(pos, blockPos)) {
            NebulaChatLogger.logText("Beacon Solver", "Beacon block at " + pos.toShortString());
         }

         blockPos = pos;
         if (!BeaconMenuOpener.INSTANCE.canHandleBlockPos(pos)) {
            tickCounter++;
            if (tickCounter >= 2) {
               this.applyLabel("Couldn't get within reach of the " + currentSkyblockBeaconLocation.getLabel());
            } else {
               this.updateStateExtra();
            }
         } else {
            this.updateStateSecondary();
         }
      }
   }

   public static final Unit onLabelExtra(String str) {
      if (INSTANCE.isRunning() && currentTravelOption == BeaconSolverFeature.TravelOption.CLOSER) {
         NebulaChatLogger.logText("Beacon Solver", "Couldn't walk closer to the " + currentSkyblockBeaconLocation.getLabel() + " (" + str + ")");
         INSTANCE.updateStateNext();
      }

      return Unit.INSTANCE;
   }

   private void updateStatePending() {
      if (this.isRunning() && currentTravelOption == BeaconSolverFeature.TravelOption.TUNING) {
         this.updateStateSecondary();
      }
   }

   public static final void updateStateCurrent() {
      if (INSTANCE.isRunning() && currentTravelOption == BeaconSolverFeature.TravelOption.RETURN) {
         INSTANCE.updateStateActive();
      }
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   private void updateStateInitial() {
      if (!BeaconTunerSolver.INSTANCE.isEnabled()) {
         this.applyEnabled(false);
      } else {
         String labelAlt = currentSkyblockBeaconLocation.getLabelAlt();
         if ((labelAlt != null) && (!StringsKt.equals(labelAlt, "AVAILABLE", true))) {
            BeaconTunerSolver.INSTANCE.updateStatePrimary();
            this.handleBeaconSolver();
         } else if (KotlinStdlib.durationCompare(context.getElapsedDuration(), TIMESTAMP_SECONDARY) >= 0) {
            BeaconTunerSolver.INSTANCE.updateStatePrimary();
            String label = currentSkyblockBeaconLocation.getLabel();
            long val = KotlinReflectBridge.Duration_getInWholeMinutes_impl(TIMESTAMP_SECONDARY);
            String str = label;
            this.applyLabel("Couldn't tune the " + str + " in " + val + " minutes");
         }
      }
   }

   private void updateStateFinal() {
      if (this.getEnabled() && MacroLifecycleManager.INSTANCE.getActiveMacro() == ForagingMacroFeature.INSTANCE && ForagingMacroFeature.INSTANCE.isForaging()) {
         SkyblockBeaconLocation skyblockBeaconLocation = SkyblockBeaconLocation.Companion.getSkyblockBeaconLocation();
         if (skyblockBeaconLocation != null) {
            SkyblockBeaconLocation skyblockBeaconLocation2 = skyblockBeaconLocation;
            if (skyblockBeaconLocation2.getItems() == null) {
               this.applySkyblockBeaconLocation(skyblockBeaconLocation2);
            } else {
               tickCounterSecondary = 0;
               String labelAlt = skyblockBeaconLocation2.getLabelAlt();
               if (labelAlt != null) {
                  String str = labelAlt;
                  if (StringsKt.equals(str, "AVAILABLE", true) && System.INSTANCE.now().compareTo(startedAt) >= 0) {
                     if (!ForagingMacroFeature.INSTANCE.isPaused()
                        && ForagingMacroFeature.INSTANCE.shouldReturnBack()
                        && !HotbarSwapManager.INSTANCE.isState()
                        && !PathfindingEngine.INSTANCE.shouldPathfindingEngineFast()) {
                        LocalPlayer player = MinecraftAccessor.getPlayer();
                        if (((player != null) && (player.onGround())) && MinecraftAccessor.getInstance().gui.screen() == null) {
                           ForagingMacroFeature.INSTANCE.pause(MacroInterruptType.BEACON);
                           MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
                           this.executeNativeSkyblockBeaconLocation(
                              skyblockBeaconLocation2, new BeaconSolverFeature.TaskHolder(((Runnable) BeaconSolverFeature::updateStateFallback))
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static final class TaskHolder {
      public final Runnable task;
      public static final int COUNT = 8;

      public TaskHolder(Runnable task2) {
         this.task = task2;
      }

      public final Runnable getTask() {
         return this.task;
      }
   }

   public static enum TravelOption {
      TRAVEL,
      OPENING,
      CLOSER,
      TUNING,
      CHECK,
      RETURN;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }



   



}
