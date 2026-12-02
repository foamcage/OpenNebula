package zip.nebula.client.feature.farming;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.painter.Painter;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Stream;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.GridIntArraySetting;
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
import zip.nebula.client.core.InputInterceptor;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.detector.LowBpsFailsafe;
import zip.nebula.client.feature.failsafes.RotationFailsafeFeature;
import zip.nebula.client.feature.failsafes.TeleportFailsafeFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.RunRouteAction;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.farming.FarmingModule;
import zip.nebula.client.module.farming.PestsModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.PersonalCompactorManager;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MouseUngrabController;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.macro.BlocksPerSecondTracker;
import zip.nebula.client.feature.farming.macro.CropFeverTracker;
import zip.nebula.client.feature.farming.macro.FarmSegmentType;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.macro.FarmingToolCatalog;
import zip.nebula.client.feature.farming.macro.JacobSContestFeature;
import zip.nebula.client.feature.farming.macro.JacobsContestTracker;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
import zip.nebula.client.feature.farming.macro.SqueakyMousematController;
import zip.nebula.client.feature.farming.pest.AutoPestRepellentFeature;
import zip.nebula.client.feature.farming.pest.AutoPestTrapsFeature;
import zip.nebula.client.feature.farming.pest.AutoSprayonatorFeature;
import zip.nebula.client.feature.farming.pest.LassoPestsFeature;
import zip.nebula.client.feature.farming.pest.PestExchangeTask;
import zip.nebula.client.feature.farming.pest.PestSwapSettings;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingNode;
import zip.nebula.client.feature.farming.route.FarmingPosition;
import zip.nebula.client.feature.farming.route.FarmingRouteLane;
import zip.nebula.client.feature.farming.route.FarmingRouteSnapshot;
import zip.nebula.client.feature.farming.visitor.GuestVisitFailsafeFeature;
public final class FarmingMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final FarmingMacroFeature INSTANCE = new FarmingMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(
            FarmingMacroFeature.class, "switchDelay", "getSwitchDelay()Lzip/nebula/client/config/setting/MinMaxValue;", 0
         ),
         new PropertyReference1Impl(FarmingMacroFeature.class, "handleVisitors", "getHandleVisitors()Z", 0),
         new PropertyReference1Impl(FarmingMacroFeature.class, "visitorsDuringContest", "getVisitorsDuringContest()Z", 0),
         new PropertyReference1Impl(FarmingMacroFeature.class, "handlePests", "getHandlePests()Z", 0),
         new PropertyReference1Impl(FarmingMacroFeature.class, "cleanPestsOnPath", "getCleanPestsOnPath()Z", 0),
         new PropertyReference1Impl(FarmingMacroFeature.class, "pathPestFov", "getPathPestFov()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(FarmingMacroFeature.class, "pestCleanupTiming", "getPestCleanupTiming()I", 0),
         new PropertyReference1Impl(FarmingMacroFeature.class, "contestPestCleanupTiming", "getContestPestCleanupTiming()I", 0),
         new PropertyReference1Impl(FarmingMacroFeature.class, "pestThreshold", "getPestThreshold()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(FarmingMacroFeature.class, "pestSpawns", "getPestSpawns()I", 0),
         new PropertyReference1Impl(FarmingMacroFeature.class, "showHud", "getShowHud()Z", 0),
         new PropertyReference1Impl(FarmingMacroFeature.class, "renderFarmingNodes", "getRenderFarmingNodes()Z", 0)
      };
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "General", null, 2, null);
   public static final SettingCategory visitorsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Visitors", null, 2, null);
   public static final SettingCategory pestsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Pests", null, 2, null);
   public static final SettingCategory displayCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Display", null, 2, null);
   public static final KeybindSetting context = SettingCategory.invokeWithDefaultsItem(
      generalCategory,
      InputController.INSTANCE.getKeyFromCode(-1),
      "Toggle " + INSTANCE.getMacroName(),
      null,
      ((kotlin.jvm.functions.Function1) boolVal -> FarmingMacroFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())),
      null,
      null,
      52,
      null
   );
   public static final RangeSliderSetting switchDelaySetting = SettingCategory.invokeWithDefaultsAlt(
      generalCategory, 50.0, 150.0, "Switch Delay", "Delay between lane switches (ms)", 0.0, 1000.0, 0, null, null, 448, null
   );
   public static final MacroTravelSettings macroTravel;
   public static final ToggleSetting handleVisitorsSetting = SettingCategory.invokeWithDefaults(
      visitorsCategory, true, "Handle Visitors", "Visitor handling is reserved for setup farming", null, null, 24, null
   );
   public static final ToggleSetting visitorsDuringContestSetting = SettingCategory.invokeWithDefaults(
      visitorsCategory,
      false,
      "Serve Visitors During Jacob's Contest",
      "Serves visitors while farming a contest crop",
      ((kotlin.jvm.functions.Function0) FarmingMacroFeature::isInactiveSecondary),
      null,
      16,
      null
   );
   public static final ToggleSetting handlePestsSetting = SettingCategory.invokeWithDefaults(pestsCategory, true, "Handle Pests", null, null, null, 28, null);
   public static final ToggleSetting cleanPestsOnPathSetting = SettingCategory.invokeWithDefaults(
      pestsCategory, true, "Clean Pests On The Path", null, ((kotlin.jvm.functions.Function0) FarmingMacroFeature::isReadyActive), null, 20, null
   );
   public static final SliderSetting pathPestFovSetting = SettingCategory.invokeWithDefaults(
      pestsCategory, 90, "Path Pest FOV", null, 10, 360, 0, null, ((kotlin.jvm.functions.Function0) FarmingMacroFeature::isInactiveFallback), null, 324, null
   );
   public static final DropdownSetting pestCleanupTimingDelegate;
   public static final DropdownSetting contestPestCleanupTimingDelegate;
   public static final SliderSetting pestThresholdSetting = SettingCategory.invokeWithDefaults(
      pestsCategory,
      4,
      "Pest Threshold",
      "Minimum alive Pests before farming pauses to clean them",
      1,
      8,
      0,
      null,
      ((kotlin.jvm.functions.Function0) FarmingMacroFeature::isInactivePrimary),
      null,
      320,
      null
   );
   public static final DropdownSetting pestSpawnsDelegate;
   public static final GridIntArraySetting contextPrimary;
   public static final ToggleSetting showHudDelegate;
   public static final List items;
   public static final ToggleSetting renderFarmingNodesDelegate;
   public static final NamedSettingOption farmingReturnBack;
   public static final AreaRequirement contextSecondary;
   public static final List itemsPrimary;
   public static final MacroStatsTracker.NamedEntry rewarps;
   public static final MacroStatsTracker.NamedEntry bPS;
   public static FarmingRouteSnapshot farmingRouteSnapshot;
   public static FarmingRouteLane farmingRouteLane;
   public static final MutableState uiState;
   public static int tickCounter;
   public static final CooldownTimer contextFallback;
   public static final CooldownTimer contextExtra;
   public static final CooldownTimer contextAux;
   public static final CooldownTimer contextNext;
   public static final CooldownTimer contextAlt;
   public static final CooldownTimer contextActive;
   public static final CooldownTimer contextCached;
   public static boolean enabled;
   public static Vec3 vec;
   public static FarmSetup farmSetup;
   public static Integer index;
   public static final CooldownTimer contextPending;
   public static final CooldownTimer contextCurrent;
   public static boolean enabledPrimary;
   public static final List itemsSecondary;
   public static int count;
   public static final List itemsFallback;

   String computeLabel(FarmingRouteLane farmingRouteLane2) {
        return FarmingMacroTasks.computeLabel(this, farmingRouteLane2);
    }

   public static final Unit runCallback() {
      INSTANCE.applyEnabled(true);
      return Unit.INSTANCE;
   }

   boolean isReady() {
        return FarmingMacroTasks.isReady(this);
    }

   public static final Unit runCallbackPrimary() {
      INSTANCE.applyEnabled(true);
      return Unit.INSTANCE;
   }

   static final Unit onIndex(Integer intVal, FarmSetup farmSetup2, String str) {
        return FarmingMacroTasks.onIndex(intVal, farmSetup2, str);
    }

   public final MacroStatsTracker.NamedEntry getBPS() {
      return bPS;
   }

   boolean canHandleLabel(String str) {
      HotbarSlotStack.INSTANCE.resetState();
      NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
      return false;
   }

   boolean canHandleFarmingRouteLane(FarmingRouteLane farmingRouteLane2, Vec3 vec2) {
      return farmingRouteLane2.resolveDistanceForVec(vec2) >= 1.0;
   }

   static final CharSequence resolveTextForFarmSetup(FarmSetup farmSetup2) {
      return farmSetup2.getName();
   }

   boolean isReadyPrimary() {
      if (!MinecraftAccessor.getPlayer().getAbilities().flying) {
         return false;
      } else {
         MovementController.OverrideClientInput.INSTANCE.setOverrides(false, false, false, false, false, true, false);
         InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
         InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
         return true;
      }
   }

   @Subscribe
   public final void onFailsafeTriggerEvent(FailsafeTriggerEvent failsafeTriggerEvent) {
      if (Objects.equals(failsafeTriggerEvent.getDetector(), TeleportFailsafeFeature.INSTANCE) || Objects.equals(failsafeTriggerEvent.getDetector(), RotationFailsafeFeature.INSTANCE)) {
         contextAux.reset();
         this.applyNoneOption(FarmingMacroFeature.NoneOption.SUSPENDED);
      }
   }

   public final int[] getCountArray() {
      return (int[])contextPrimary.getValue();
   }

   final void executeNativeIndex(Integer intVal) {
      FarmSetup targetSetup = farmSetup;
      if (targetSetup != null) {
         FarmingPosition spawnPos = targetSetup.getFarmingPosition();
         if (spawnPos != null) {
            PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
               ((Runnable)() -> FarmingMacroFeature.processFarmSetup(targetSetup)),
               ((Function1)str -> FarmingMacroFeature.onIndex(intVal, targetSetup, (String)str))
            );
            PathfindingEngine.handlePathfindingEngineExtra(
               PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(spawnPos.getBlockPos()), this.getTravelConfig(), settings, null, 8, null
            );
         }
      }
   }

   int getContestPestCleanupTiming() {
      return ((Number)contestPestCleanupTimingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue();
   }

   void setUiState(FarmingMacroFeature.NoneOption noneOption) {
      MutableState state = uiState;
      state.setValue(noneOption);
   }

   public static final Unit runCallbackSecondary() {
      INSTANCE.applyEnabled(false);
      return Unit.INSTANCE;
   }

   @Override
   public void onFullPause() {
      boolean wasSwapping = this.isReadyAux();
      for (Object obj : itemsSecondary) {
         ((SubTaskBase)obj).stopIfRunning();
      }

      PestSwapSettings.INSTANCE.updateState();
      this.updateStateAux();
      if (this.getNoneOption() == FarmingMacroFeature.NoneOption.RETURNING) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      processFarmingMacroFeature(this, true, true, false, 4, null);
      this.applyNoneOption(wasSwapping ? FarmingMacroFeature.NoneOption.REWARP : FarmingMacroFeature.NoneOption.FIND_LANE);
      farmingRouteLane = null;
   }

   public static final Unit resolveVisitorsServed() {
      NebulaChatLogger.processText(INSTANCE.getMacroName(), "Visitors served");
      farmingRouteLane = null;
      INSTANCE.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
      return Unit.INSTANCE;
   }

   @Override
   public void resetTransientState() {
      farmingRouteSnapshot = null;
      farmingRouteLane = null;
      this.applyNoneOption(FarmingMacroFeature.NoneOption.NONE);
      tickCounter = 0;
      enabledPrimary = false;
      enabled = false;
      vec = null;
      this.updateStateAux();
      SqueakyMousematController.INSTANCE.resetState();
   }

   @Override
   public MacroTravelTask createReturnRoute() {
      return new FarmingMacroFeature.FailedToRunRouteHolder();
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return contextSecondary;
   }

   @Override
   public boolean isBusy() {
      if (SkyBlockProfileTracker.INSTANCE.isProfileReady()) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "You can't farm in someone else's Garden!");
         return false;
      } else if (!FarmingRouteStore.INSTANCE.isReady() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Your farms haven't loaded yet, try again in a moment.");
         return false;
      } else {
         if (FarmingRouteStore.INSTANCE.isReady()) {
            boolean hasFinished = false;
            for (Object item : FarmingRouteStore.INSTANCE.getItems()) {
               if (FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot((FarmSetup)item).isState()) {
                  hasFinished = true;
                  break;
               }
            }

            if (!hasFinished) {
               zip.nebula.client.feature.farming.route.FarmEditorFeature.INSTANCE.applyLabelSecondary("You don't have a finished farm yet!");
               return false;
            }
         }

         return true;
      }
   }

   String computeLabelPrimary(FarmingRouteLane farmingRouteLane2) {
        return FarmingMacroTasks.computeLabelPrimary(this, farmingRouteLane2);
    }

   void applySkyblockCropType(SkyblockCropType skyblockCropType) {
      this.applyNoneOption(FarmingMacroFeature.NoneOption.PREPARING_TOOL);
      FarmingToolCatalog.INSTANCE.updateWheat(skyblockCropType, ((kotlin.jvm.functions.Function1) boolVal -> FarmingMacroFeature.onSkyblockCropType(skyblockCropType, ((java.lang.Boolean) boolVal).booleanValue())));
   }

   public static final boolean isInactive() {
      return !INSTANCE.getHandlePests();
   }

   public final SkyblockCropType getSkyblockCropType() {
      if (farmingRouteSnapshot != null) {
         FarmSetup setup = farmingRouteSnapshot.getSetup();
         if (setup != null) {
            return setup.getFarmType();
         }
      }

      return null;
   }


   void updateState() {
      farmingRouteLane = null;
      this.applyTimestamp(
         KotlinStdlib.durationUnbox((Duration)RangesKt.coerceAtLeast(
               KotlinStdlib.durationBox(this.getTimestamp()),
               KotlinStdlib.durationBox(DurationKt.toDuration(500, DurationUnit.MILLISECONDS))
            ))
      );
      NebulaChatLogger.logText(
         this.getMacroName(),
         "Rewarp completed at pos=" + NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position()) + ", reacquiring after delay"
      );
      this.applyNoneOption(FarmingMacroFeature.NoneOption.FIND_LANE);
   }

   public static final Unit runCallbackFallback() {
      INSTANCE.runNativeAction();
      return Unit.INSTANCE;
   }

   public static final Unit runCallbackExtra() {
      NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Failed to serve visitors");
      farmingRouteLane = null;
      INSTANCE.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
      return Unit.INSTANCE;
   }

   public static final Unit runCallbackAux() {
      INSTANCE.applyEnabled(true);
      return Unit.INSTANCE;
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getHandlePests();
   }

   public final boolean getHandlePests() {
      return (Boolean)handlePestsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final int getPestSpawns() {
      return ((Number)pestSpawnsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9])).intValue();
   }

   void updateStatePrimary() {
        FarmingMacroTasks.updateStatePrimary(this);
    }

   public static final Unit onContext(PestVacuumController.Settings settings) {
      PestVacuumController.INSTANCE.processUnit(Unit.INSTANCE, settings);
      return Unit.INSTANCE;
   }

   public final void setEnabledPrimary(boolean flag) {
      enabledPrimary = flag;
   }

   void handleTeleportingTo(int idx) {
      NebulaChatLogger.logText(
         this.getMacroName(),
         "Teleporting to " + (idx == 0 ? "the Barn" : "Plot " + idx) + " for '" + (farmSetup != null ? farmSetup.getName() : null) + "'"
      );
      index = idx;
      contextPending.reset();
      NebulaChatLogger.valueWithDefaults("/tptoplot " + (idx == 0 ? "barn" : idx), false, 2, null);
   }


   @Override
   public void onDisable() {
      VisitorServiceTask.INSTANCE.stopTask();
      PestSwapSettings.INSTANCE.updateState();
      processFarmingMacroFeature(this, true, true, false, 4, null);
      this.resetTransientState();
   }



   boolean isReadySecondary() {
        return FarmingMacroTasks.isReadySecondary(this);
    }

   void applyFarmingInput(FarmingInput farmingInput, boolean flag) {
        FarmingMacroTasks.applyFarmingInput(this, farmingInput, flag);
    }

   void updateStateSecondary() {
        FarmingMacroTasks.updateStateSecondary(this);
    }

   void updateStateFallback() {
        FarmingMacroTasks.updateStateFallback(this);
    }

   public static final boolean isReadyFallback() {
      return !PestVacuumController.INSTANCE.isRunning() && !VisitorServiceTask.INSTANCE.isRunning();
   }

   public final void applyCount(int idx) {
      int index2 = PestVacuumController.INSTANCE.getItems().indexOf(idx);
      if (index2 >= 0 && this.resolveUnknownOptionForCount(idx) == FarmingMacroFeature.UnknownOption.UNKNOWN) {
         GridIntArraySetting gridIntArraySetting = contextPrimary;
         int[] countArray = this.getCountArray();
         int[] idxs = Arrays.copyOf(countArray, countArray.length);
         GridIntArraySetting gridIntArraySetting2 = gridIntArraySetting;
         idxs[index2] = FarmingMacroFeature.UnknownOption.BLACKLISTED.ordinal();
         gridIntArraySetting2.setValue(idxs);
      }
   }

   public static final Unit onLabel(String str) {
      if (INSTANCE.getNoneOption() != FarmingMacroFeature.NoneOption.RETURNING) {
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Couldn't get back to the farm, warping");
         INSTANCE.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
         return Unit.INSTANCE;
      }
   }

   public static final Unit onSkyblockCropType(SkyblockCropType skyblockCropType, boolean flag) {
      if (INSTANCE.getNoneOption() != FarmingMacroFeature.NoneOption.PREPARING_TOOL || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE)) {
         return Unit.INSTANCE;
      } else if (!flag) {
         INSTANCE.applyLabelPrimary("Couldn't move your " + skyblockCropType.getLabel() + " tool into the hotbar.");
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.logText(INSTANCE.getMacroName(), "Moved " + skyblockCropType.getLabel() + " tool into the hotbar");
         farmingRouteLane = null;
         INSTANCE.applyNoneOption(FarmingMacroFeature.NoneOption.FIND_LANE);
         return Unit.INSTANCE;
      }
   }

   public static final boolean isReadyExtra() {
      return INSTANCE.getShowHud();
   }

   Number getPathPestFov() {
      return (Number)pathPestFovSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   boolean canHandleFarmingInput(FarmingInput farmingInput) {
        return FarmingMacroTasks.canHandleFarmingInput(this, farmingInput);
    }

   @Override
   public List getCustomFailsafes() {
      return itemsPrimary;
   }

   @Override
   public boolean shouldReturnBack() {
        return FarmingMacroTasks.shouldReturnBack(this);
    }

   void updateStateExtra() {
      FarmSetup farmSetup2 = farmingRouteSnapshot != null ? farmingRouteSnapshot.getSetup() : null;
      FarmingPosition farmingPosition = FarmingRouteStore.INSTANCE.getFarmingPosition();
      boolean flag = (farmSetup2 != null ? farmSetup2.getFarmingPosition() : null) != null && farmingPosition != null && !Objects.equals(farmingPosition, farmSetup2.getFarmingPosition());
      processFarmingMacroFeature(this, false, true, false, 4, null);
      boolean matched = flag && !FarmRouteValidator.matchesFarmRouteValidator(FarmRouteValidator.INSTANCE, farmingRouteSnapshot, WorldUtils.topCenterOf(farmingPosition.getBlockPos()), 0.0, 4, null);
      if (!flag || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN || !matched && !FarmingRouteStore.INSTANCE.isReadyPrimary()) {
         if (this.getNoneOption() != FarmingMacroFeature.NoneOption.REWARP) {
            this.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
         }

         if (CooldownTimer.hasElapsedWithDefaults(contextNext, false, 1, null)) {
            rewarps.applyDistance(1.0);
            vec = MinecraftAccessor.getPlayer().position();
            NebulaChatLogger.valueWithDefaults("/warp garden", false, 2, null);
            BlocksPerSecondTracker.INSTANCE.updateState();
            contextAlt.reset();
            this.applyNoneOption(FarmingMacroFeature.NoneOption.WAIT_REWARP);
         }
      } else {
         NebulaChatLogger.logText(
            this.getMacroName(), "Garden spawn is " + (matched ? "off the farm" : "mid-farm") + ", flying to the start of '" + farmSetup2.getName() + "'"
         );
         farmSetup = farmSetup2;
         this.runNativeAction();
      }
   }

   void updateStateAux() {
      if (farmSetup != null) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      farmSetup = null;
      index = null;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return context;
   }

   void updateStateNext() {
      if (index != null) {
         int idx = index;
         ChunkPos chunkPos = MinecraftAccessor.getPlayer().chunkPosition();
         Iterable intRange = new IntRange(-2, 2);
         int index2 = 0;
         boolean flag;
         if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
            flag = true;
         } else {
            Iterator it = intRange.iterator();

            while (true) {
               if (!it.hasNext()) {
                  flag = true;
                  break;
               }

               int index3 = ((IntIterator)it).nextInt();
               int index4 = index3;
               Iterable intRange2 = new IntRange(-2, 2);
               if (intRange2 instanceof Collection && ((Collection)intRange2).isEmpty()) {
                  flag = true;
               } else {
                  Iterator it2 = intRange2.iterator();

                  flag = true;
                  while (it2.hasNext()) {

                     int index5 = ((IntIterator)it2).nextInt();
                     if (!MinecraftAccessor.getLevel().getChunkSource().hasChunk(chunkPos.x() + index4, chunkPos.z() + index5)) {
                        flag = false;
                        break;
                     }
                  }
               }

               if (!flag) {
                  flag = false;
                  break;
               }
            }
         }

         boolean matched = flag;
         if (PestVacuumController.INSTANCE.computeCount(MinecraftAccessor.getPlayer().position()) == idx && matched
            || CooldownTimer.hasElapsedWithDefaults(contextPending, false, 1, null)) {
            index = null;
            Integer intVal = idx;
            index2 = intVal.intValue();
            boolean matched2 = index2 == 0;
            this.executeNativeIndex(matched2 ? intVal : null);
         }
      }
   }

   void updateStateAlt() {
        FarmingMacroTasks.updateStateAlt(this);
    }

   @Override
   public boolean onEnable() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      }

      Vec3 playerPos = player.position();
      FarmSetup editorSetup = zip.nebula.client.feature.farming.route.FarmEditorFeature.INSTANCE.getFarmSetup();
      FarmSetup selectedSetup = null;
      if (editorSetup != null
         && zip.nebula.client.feature.farming.route.FarmEditorFeature.INSTANCE.isUiState()
         && FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(editorSetup).isState()) {
         selectedSetup = editorSetup;
      }

      if (selectedSetup == null) {
         selectedSetup = FarmingRouteStore.INSTANCE.resolveFarmSetupForVec(playerPos);
      }

      if (selectedSetup == null) {
         selectedSetup = this.resolveFarmSetupForVec(playerPos);
      }

      if (selectedSetup == null) {
         FarmingPosition gardenSpawn = FarmingRouteStore.INSTANCE.getFarmingPosition();
         if (gardenSpawn != null) {
            selectedSetup = FarmingRouteStore.INSTANCE.resolveFarmSetupForVec(WorldUtils.topCenterOf(gardenSpawn.getBlockPos()));
         }
      }

      if (selectedSetup == null) {
         StringBuilder names = new StringBuilder();
         boolean first = true;
         for (Object item : FarmingRouteStore.INSTANCE.getItems()) {
            if (!first) {
               names.append(", ");
            }

            names.append(resolveTextForFarmSetup((FarmSetup)item));
            first = false;
         }

         zip.nebula.client.feature.farming.route.FarmEditorFeature.INSTANCE.applyLabelSecondary(
            "Stand on or near one of your farms, or start on a farm once so the macro can move your Garden spawn there. Farms: " + names + "."
         );
         return false;
      }

      FarmingRouteStore.INSTANCE.resolvePayloadForLabel(selectedSetup.getName());
      FarmingRouteSnapshot snapshot = FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(selectedSetup);
      SkyblockCropType cropType = selectedSetup.getFarmType();
      if (cropType == null) {
         return this.canHandleLabel("Farm '" + selectedSetup.getName() + "' has no crop selected!");
      }

      String swapBlocker = PestSwapSettings.INSTANCE.getLabel();
      if (swapBlocker != null) {
         return this.canHandleLabel(swapBlocker);
      }

      String contestBlocker = JacobSContestFeature.INSTANCE.getLabel();
      if (contestBlocker != null) {
         return this.canHandleLabel(contestBlocker);
      }

      String exchangeBlocker = PestExchangeTask.INSTANCE.getLabel();
      if (exchangeBlocker != null) {
         return this.canHandleLabel(exchangeBlocker);
      }

      String sprayBlocker = AutoSprayonatorFeature.INSTANCE.getLabel();
      if (sprayBlocker != null) {
         return this.canHandleLabel(sprayBlocker);
      }

      String repellentBlocker = AutoPestRepellentFeature.INSTANCE.getLabelPrimary();
      if (repellentBlocker != null) {
         return this.canHandleLabel(repellentBlocker);
      }

      if (this.getHandlePests()) {
         String trapsBlocker = AutoPestTrapsFeature.INSTANCE.getLabel();
         if (trapsBlocker != null) {
            return this.canHandleLabel(trapsBlocker);
         }

         String lassoBlocker = LassoPestsFeature.INSTANCE.getText();
         if (lassoBlocker != null) {
            return this.canHandleLabel(lassoBlocker);
         }

         String pestTravelBlocker = PestMacroFeature.INSTANCE.getTravelConfig().getText();
         if (pestTravelBlocker != null) {
            return this.canHandleLabel(pestTravelBlocker);
         }
      }

      if (this.getHandleVisitors()) {
         String visitorTravelBlocker = VisitorsMacroFeature.INSTANCE.getTravelConfig().getText();
         if (visitorTravelBlocker != null) {
            return this.canHandleLabel(visitorTravelBlocker);
         }
      }

      boolean inHotbar = FarmingToolCatalog.INSTANCE.canHandleWheat(cropType);
      if (!inHotbar && !FarmingToolCatalog.INSTANCE.canHandleWheatSecondary(cropType)) {
         return this.canHandleLabel("You don't have a " + cropType.getLabel() + " farming tool in your inventory!");
      }

      FarmingRouteLane startLane = FarmRouteValidator.INSTANCE.computeFarmingRouteLane(snapshot, playerPos);
      farmingRouteSnapshot = snapshot;
      tickCounter = 0;
      count = player.getInventory().getSelectedSlot();
      SqueakyMousematController.INSTANCE.resetState();
      NebulaChatLogger.processText(this.getMacroName(), "Farming " + selectedSetup.getName() + " (" + cropType.getLabel() + ")");
      BlockPos playerBlock = WorldUtils.toBlockPos(playerPos);
      Iterator posIt = zip.nebula.client.util.world.BlockQueryUtil.boxPositions(playerBlock.offset(-5, -1, -5), playerBlock.offset(5, 4, 5)).iterator();
      while (posIt.hasNext()) {
         BlockPos pos = (BlockPos)posIt.next();
         if (WorldUtils.getBlockStateOrCached(pos).is(net.minecraft.tags.BlockTags.WOODEN_TRAPDOORS)) {
            NebulaChatLogger.processTextPrimary(
               this.getMacroName(),
               "Wooden trapdoors near you may prevent etherwarping out of the farm. Please replace them with iron trapdoors."
            );
            break;
         }
      }

      if (startLane != null) {
         farmingRouteLane = startLane;
         NebulaChatLogger.logText(
            this.getMacroName(),
            "Start acquired "
               + this.computeLabelPrimary(startLane)
               + " laneDistance="
               + NebulaRuntime.formatText(startLane.resolveDistanceForVecSecondary(playerPos))
               + " pos="
               + NebulaRuntime.resolveTextEntry(playerPos)
         );
         this.applyNoneOption(FarmingMacroFeature.NoneOption.ROTATE);
         contextFallback.reset();
      } else if (FarmRouteValidator.matchesFarmRouteValidator(FarmRouteValidator.INSTANCE, snapshot, playerPos, 0.0, 4, null)) {
         this.applyVec(this.computeVecPrimary(snapshot), false);
      } else if (FarmRouteValidator.INSTANCE.canHandleFarmingRouteSnapshot(snapshot, playerPos, 10.0)) {
         this.applyVec(this.computeVec(snapshot), true);
      } else {
         this.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
      }

      if (!inHotbar) {
         this.applySkyblockCropType(cropType);
      }

      return true;
   }

   public final String getLabel() {
      return NebulaRuntime.resolveTextAlt(this.getNoneOption().name());
   }

   public final FarmingMacroFeature.UnknownOption resolveUnknownOptionForCount(int idx) {
        return FarmingMacroTasks.resolveUnknownOptionForCount(this, idx);
    }

   @Subscribe
   public final void onPre(HandleKeybindsEvent.Pre pre) {
      if (this.isReadyPending()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && MinecraftAccessor.getInstance().options.keyAttack.isDown()
         && InputController.INSTANCE.getClickCount(MinecraftAccessor.getInstance().options.keyAttack) <= 0) {
         if (!MinecraftAccessor.getInstance().mouseHandler.isMouseGrabbed()
            && !MouseUngrabController.INSTANCE.isMouseUngrabbed()
            && !InputInterceptor.INSTANCE.isIntercepting()) {
            InputController.INSTANCE.leftClick();
         }
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
        FarmingMacroTasks.onReceive(this, receive);
    }

   @Override
   public NamedSettingOption getTargetLocation() {
      return farmingReturnBack;
   }

   public static final Unit onEnabled(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }


   Vec3 computeVec(FarmingRouteSnapshot farmingRouteSnapshot2) {
        return FarmingMacroTasks.computeVec(this, farmingRouteSnapshot2);
    }

   void applyTimestamp(long longVal) {
      if (KotlinStdlib.durationCompare(longVal, contextExtra.getRemainingDuration()) > 0) {
         contextExtra.setBaseDuration(longVal);
         contextExtra.reset();
      }
   }

   public static final Unit onContextPrimary(PestVacuumController.Settings settings) {
      AutoPestTrapsFeature.INSTANCE.applyUnit(Unit.INSTANCE, ((kotlin.jvm.functions.Function0) () -> FarmingMacroFeature.onContext(settings)));
      return Unit.INSTANCE;
   }

   @Override
   public void onSchedulerBreakStart() {
      // Pausing state and subtask teardown are handled in onFullPause().
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getHandleVisitors();
   }

   boolean isReadyAux() {
      return this.getNoneOption() == FarmingMacroFeature.NoneOption.SWAPPING_SETUP
         || this.getNoneOption() == FarmingMacroFeature.NoneOption.RESTORING_SETUP
         || this.getNoneOption() == FarmingMacroFeature.NoneOption.SWITCHING_FARM;
   }

   void updateStateActive() {
        FarmingMacroTasks.updateStateActive(this);
    }

   public static final Unit onFarmSetup(FarmSetup farmSetup2) {
      INSTANCE.applyFarmSetup(farmSetup2);
      return Unit.INSTANCE;
   }

   public static final void processFunction(Function0 action) {
      if (PestExchangeTask.INSTANCE.isReadyPrimary()) {
         PestExchangeTask.INSTANCE.applyUnit(Unit.INSTANCE, action);
      } else {
         action.invoke();
      }
   }

   public final boolean getRenderFarmingNodes() {
      return (Boolean)renderFarmingNodesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getCleanPestsOnPath() || LassoPestsFeature.INSTANCE.getEnabled();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }

   FarmSetup resolveFarmSetupForVec(Vec3 vec2) {
        return FarmingMacroTasks.resolveFarmSetupForVec(this, vec2);
    }









   void applyNoneOption(FarmingMacroFeature.NoneOption noneOption) {
      NebulaChatLogger.logText(this.getMacroName(), this.getUiState() + " -> " + noneOption);
      if (noneOption == FarmingMacroFeature.NoneOption.REWARP) {
         contextNext.reset();
      }

      this.setUiState(noneOption);
   }



   Runnable resolveTaskForFunction(Function0 action) {
      return ((Runnable) () -> FarmingMacroFeature.processFunction(action));
   }

   void applyLabel(String str) {
        FarmingMacroTasks.applyLabel(this, str);
    }

   public static final void processFarmingMacroFeature(FarmingMacroFeature farmingMacroFeature, String str) {
      farmingMacroFeature.applyLabelPrimary(str);
   }

   @Override
   public boolean isInCriticalAction() {
      return this.getNoneOption() == FarmingMacroFeature.NoneOption.MOVING;
   }

   @Override
   public List getFeatureSettings() {
      return items;
   }

   public static final boolean isReadyNext() {
      return PestVacuumController.INSTANCE.isRunning();
   }

   void applyFarmSetup(FarmSetup farmSetup2) {
      this.updateStateAux();
      FarmingRouteStore.INSTANCE.resolvePayloadForLabel(farmSetup2.getName());
      farmingRouteSnapshot = FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(farmSetup2);
      farmingRouteLane = null;
      this.applyNoneOption(FarmingMacroFeature.NoneOption.FIND_LANE);
   }

   public static final void updateStateCached() {
      if (INSTANCE.getNoneOption() == FarmingMacroFeature.NoneOption.RETURNING) {
         farmingRouteLane = null;
         INSTANCE.applyNoneOption(FarmingMacroFeature.NoneOption.FIND_LANE);
      }
   }

   FarmingMacroFeature.NoneOption getNoneOption() {
      return this.getUiState();
   }

   public FarmingMacroFeature() {
      super("Farming Macro", FarmingModule.INSTANCE, null, 0L, 12, null);
   }

   static {
FeatureBase featureBase = INSTANCE;
      MacroTravelSettings.Mode[] modes = new MacroTravelSettings.Mode[]{MacroTravelSettings.Mode.WALK, MacroTravelSettings.Mode.FLY};
      macroTravel = new MacroTravelSettings(featureBase, SetsKt.setOf(modes), SetsKt.emptySet());
      SettingCategory settingCategory = pestsCategory;
      String[] strs = new String[]{"At End Of Farm", "Immediately"};
      pestCleanupTimingDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Pest Cleanup Timing", null, strs, null, null, 52, null);
      settingCategory = pestsCategory;
      String[] strs2 = new String[]{"Wait Until Rewarp", "Immediately", "Disabled"};
      contestPestCleanupTimingDelegate = SettingCategory.invokeWithDefaultsExtra(
         settingCategory,
         0,
         "Pest Cleanup During Jacob's Contest",
         "Overrides nearby and full cleanup timing while farming a contest crop",
         strs2,
         ((kotlin.jvm.functions.Function0) FarmingMacroFeature::isInactive),
         null,
         32,
         null
      );
      settingCategory = pestsCategory;
      String[] strs3 = new String[]{"Disabled", "More (Sprayonator)", "Fewer (Repellent)"};
      pestSpawnsDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Pest Spawns", null, strs3, null, null, 52, null);
      settingCategory = pestsCategory;
      int[] idxs = new int[25];
      Iterable items2 = PestVacuumController.INSTANCE.getItems();
      String str = "Green = Allow\nRed = Deny\nGray = Auto Detect (default)";
      String str2 = "Plot Teleport Blacklist";
      int[] idxs2 = idxs;
      SettingCategory settingCategory2 = settingCategory;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));

      for (Object item : items2) {
         int idx = ((Number)item).intValue();
         list.add(String.valueOf(idx));
      }

      List list2 = (List)list;
      Collection collection = list2;
      contextPrimary = SettingCategory.invokeWithDefaultsAlt(
         settingCategory2,
         idxs2,
         str2,
         str,
         (String[])collection.toArray(new String[0]),
         5,
         5,
         SetsKt.setOf(Integer.valueOf(12)),
         2,
         ((kotlin.jvm.functions.Function0) FarmingMacroFeature::isInactiveExtra),
         null,
         512,
         null
      );
      showHudDelegate = SettingCategory.invokeWithDefaults(displayCategory, true, "Show Stats HUD", null, null, null, 28, null);
      HudPanelEntry[] hudPanelEntrys = new HudPanelEntry[]{
         HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Farming Stats",
            null,
            ((kotlin.jvm.functions.Function0) FarmingMacroFeature::isReadyAlt),
            ((kotlin.jvm.functions.Function0) FarmingMacroFeature::isReadyFallback),
            FarmingHudComposables.INSTANCE.getFunction(),
            2,
            null
         ),
         new HudPanelEntry("Pest Macro Stats", ((kotlin.jvm.functions.Function0) FarmingMacroFeature::isReadyExtra), ((kotlin.jvm.functions.Function0) FarmingMacroFeature::isReadyNext), FarmingHudComposables.INSTANCE.getFunctionPrimary())
      };
      items = CollectionsKt.listOf(hudPanelEntrys);
      renderFarmingNodesDelegate = SettingCategory.invokeWithDefaults(displayCategory, true, "Render Farming Nodes", null, null, null, 28, null);
      farmingReturnBack = new WarpRoute("Farming Return Back", "garden", SkyBlockProfileTracker.Stage.GARDEN, CollectionsKt.emptyList());
      contextSecondary = new AreaRequirement(SkyBlockProfileTracker.Stage.GARDEN.getSecondaryText(), ((kotlin.jvm.functions.Function0) FarmingMacroFeature::isReadyCurrent));
      FailsafeDetector[] failsafeDetectors = new FailsafeDetector[]{
         FarmingMacroFeature.CobwebFailsafe.INSTANCE, FarmingMacroFeature.InvalidSpawnFailsafe.INSTANCE, LowBpsFailsafe.INSTANCE, GuestVisitFailsafeFeature.INSTANCE, FarmingMacroFeature.DirtBlockFailsafe.INSTANCE
      };
      itemsPrimary = CollectionsKt.listOf(failsafeDetectors);
      rewarps = INSTANCE.getSessionStats().getText("Rewarps");
      bPS = INSTANCE.getSessionStats().getText("BPS");
      uiState = ComposeStateUtils.mutableStateOf(FarmingMacroFeature.NoneOption.NONE);
      contextFallback = new CooldownTimer(KotlinStdlib.durationZero());
      contextExtra = new CooldownTimer(KotlinStdlib.durationZero());
      contextAux = new CooldownTimer(
         DurationKt.toDuration(2, DurationUnit.SECONDS),
         KotlinStdlib.durationZero(),
         DurationKt.toDuration(3, DurationUnit.SECONDS),
         null
      );
      contextNext = new CooldownTimer(
         DurationKt.toDuration(165, DurationUnit.MILLISECONDS),
         KotlinStdlib.durationZero(),
         DurationKt.toDuration(180, DurationUnit.MILLISECONDS),
         null
      );
      contextAlt = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
      contextActive = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
      contextCached = new CooldownTimer(
         DurationKt.toDuration(10, DurationUnit.SECONDS),
         KotlinStdlib.durationZero(),
         DurationKt.toDuration(10, DurationUnit.SECONDS),
         null
      );
      contextPending = new CooldownTimer(DurationKt.toDuration(8, DurationUnit.SECONDS));
      CooldownTimer cooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.MINUTES));
      cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
      contextCurrent = cooldownTimer;
      SubTaskBase[] subTaskBases = new SubTaskBase[]{
         PestVacuumController.INSTANCE,
         PestExchangeTask.INSTANCE,
         AutoSprayonatorFeature.INSTANCE,
         AutoPestRepellentFeature.INSTANCE,
         AutoPestTrapsFeature.INSTANCE,
         PersonalCompactorManager.INSTANCE,
         VisitorServiceTask.INSTANCE
      };
      itemsSecondary = CollectionsKt.listOf(subTaskBases);
      count = -1;
      String[] strs4 = new String[]{
         "[Important] This server will restart soon: Game Update",
         "[Important] This server will restart soon: Scheduled Reboot",
         "Evacuating to Hub...",
         "SERVER REBOOT!"
      };
      itemsFallback = CollectionsKt.listOf(strs4);
   }

@Override
   public MacroTravelSettings getTravelConfig() {
      return macroTravel;
   }

   static final void processFarmSetup(FarmSetup farmSetup2) {
      if (INSTANCE.getNoneOption() == FarmingMacroFeature.NoneOption.SWITCHING_FARM && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE)) {
         PestSwapSettings.INSTANCE.applyFunctionPrimary(((kotlin.jvm.functions.Function0) () -> FarmingMacroFeature.onFarmSetup(farmSetup2)), ((kotlin.jvm.functions.Function1) (_a0) -> { FarmingMacroFeature.processFarmingMacroFeature((FarmingMacroFeature)(INSTANCE), ((java.lang.String) _a0)); return kotlin.Unit.INSTANCE; }));
      }
   }

   boolean getHandleVisitors() {
      return (Boolean)handleVisitorsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final void applyFarmSetupPrimary(FarmSetup farmSetup2) {
        FarmingMacroTasks.applyFarmSetupPrimary(this, farmSetup2);
    }

   public static final void updateStatePending() {
      INSTANCE.applyEnabled(false);
   }

   public static final void processFarmingMacroFeature(FarmingMacroFeature farmingMacroFeature) {
      farmingMacroFeature.updateState();
   }

   public static final boolean isReadyAlt() {
      return INSTANCE.getShowHud();
   }

   public static void processFarmingMacroFeature(FarmingMacroFeature farmingMacroFeature, FarmingInput farmingInput, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      farmingMacroFeature.applyFarmingInput(farmingInput, flag);
   }

   void applyBlockPos(BlockPos pos) {
        FarmingMacroTasks.applyBlockPos(this, pos);
    }

   Vec3 computeVecPrimary(FarmingRouteSnapshot farmingRouteSnapshot2) {
        return FarmingMacroTasks.computeVecPrimary(this, farmingRouteSnapshot2);
    }

   boolean getCleanPestsOnPath() {
      return (Boolean)cleanPestsOnPathSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
        FarmingMacroTasks.onStart(this, start);
    }

   public final SettingCategory getPestsCategory() {
      return pestsCategory;
   }

   Number getPestThreshold() {
      return (Number)pestThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public static final boolean isReadyActive() {
      return LassoPestsFeature.INSTANCE.getEnabled();
   }

   void applyContext(PestVacuumController.Settings settings) {
      this.applyNoneOption(FarmingMacroFeature.NoneOption.SWAPPING_SETUP);
      PestSwapSettings.INSTANCE.applyFunction(((kotlin.jvm.functions.Function0) () -> FarmingMacroFeature.onContextPrimary(settings)), ((kotlin.jvm.functions.Function1) (_a0) -> { FarmingMacroFeature.processFarmingMacroFeature((FarmingMacroFeature)(this), ((java.lang.String) _a0)); return kotlin.Unit.INSTANCE; }));
   }

   long getTimestamp() {
      return DurationKt.toDuration(
         RangesKt.random(
            new LongRange(
               (long)this.getSwitchDelay().getMin(), RangesKt.coerceAtLeast((long)this.getSwitchDelay().getMax(), (long)this.getSwitchDelay().getMin())
            ),
            Random.Default
         ),
         DurationUnit.MILLISECONDS
      );
   }

   void applyVec(Vec3 vec2, boolean flag) {
      String macroName2 = this.getMacroName();
      String text = NebulaRuntime.resolveTextEntry(vec2);
      String text2 = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position());
      String text3 = text;
      NebulaChatLogger.logText(macroName2, "Travelling to the route at " + text3 + " far=" + flag + " pos=" + text2);
      this.applyNoneOption(FarmingMacroFeature.NoneOption.RETURNING);
      PathfindingEngine.Settings settings = new PathfindingEngine.Settings(((Runnable) FarmingMacroFeature::updateStateCached), ((kotlin.jvm.functions.Function1) str -> FarmingMacroFeature.onLabel((java.lang.String) str)));
      if (flag) {
         PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(vec2), this.getTravelConfig(), settings, null, 8, null);
      } else {
         PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(vec2), null, settings, null, 10, null);
      }
   }

   void applyNoneOption(JacobSContestFeature.FarmSwitch farmSwitch, String str) {
      String text;
      String text2;
      label27: {
         processFarmingMacroFeature(this, false, true, false, 4, null);
         text2 = farmSwitch.getSetup().getName();
         if (farmingRouteSnapshot != null) {
            FarmSetup setup = farmingRouteSnapshot.getSetup();
            if (setup != null) {
               text = setup.getName();
               break label27;
            }
         }

         text = null;
      }

      if (Objects.equals(text2, text)) {
         this.applyContext(new PestVacuumController.Settings(this.resolveTaskForFunction(((kotlin.jvm.functions.Function0) FarmingMacroFeature::runCallbackAux))));
      } else {
         NebulaChatLogger.processText(this.getMacroName(), "Switching to '" + farmSwitch.getSetup().getName() + "' " + str);
         farmSetup = farmSwitch.getSetup();
         if (farmSwitch.isCleanPests()) {
            this.applyContext(new PestVacuumController.Settings(this.resolveTaskForFunction(((kotlin.jvm.functions.Function0) FarmingMacroFeature::runCallbackFallback))));
         } else {
            this.runNativeAction();
         }
      }
   }

   FarmingMacroFeature.NoneOption getUiState() {
      State state = uiState;
      return (FarmingMacroFeature.NoneOption)state.getValue();
   }

   boolean getVisitorsDuringContest() {
      return (Boolean)visitorsDuringContestSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static void processFarmingMacroFeature(FarmingMacroFeature farmingMacroFeature, boolean flag, boolean flag2, boolean flag3, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag3 = true;
      }

      farmingMacroFeature.applyEnabled(flag, flag2, flag3);
   }

   public static final Unit runCallbackNext() {
      INSTANCE.applyEnabled(false);
      return Unit.INSTANCE;
   }

   void applyLabelPrimary(String str) {
      NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
   }

   long computeTimestamp(FarmingRouteLane farmingRouteLane2) {
      return KotlinStdlib.durationUnbox((Duration)ComparisonsKt.maxOf(
            KotlinStdlib.durationBox(DurationKt.toDuration(20, DurationUnit.SECONDS)),
            KotlinStdlib.durationBox(DurationKt.toDuration(farmingRouteLane2.getStart().distanceTo(farmingRouteLane2.getEnd()) / 1.5, DurationUnit.SECONDS))
         ));
   }

   public final boolean isReadyCached() {
      boolean flag;
      if (farmingRouteSnapshot != null) {
         FarmingRouteSnapshot farmingRouteSnapshot2 = farmingRouteSnapshot;
         flag = !FarmRouteValidator.matchesFarmRouteValidator(FarmRouteValidator.INSTANCE, farmingRouteSnapshot2, MinecraftAccessor.getPlayer().position(), 0.0, 4, null);
      } else {
         flag = false;
      }

      return !flag;
   }

   void updateStateCurrent() {
      if (FarmingRouteStore.INSTANCE.isReadyFallback()) {
         this.updateStateActive();
      } else if (!FarmingRouteStore.INSTANCE.isReadyPrimary()
         && !Objects.equals(
            FarmingRouteStore.INSTANCE.getFarmingPosition(), FarmRouteUtils.toRoutePos(MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()))
         )) {
         NebulaChatLogger.logText(
            this.getMacroName(), "Moving the Garden spawn to " + MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()) + " to resume here later"
         );
         NebulaChatLogger.valueWithDefaults("/setspawn", false, 2, null);
      }
   }

   public static final Unit onLabelPrimary(String str) {
      NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Couldn't turn your personal compactors on: " + str + ". Retrying in a minute.");
      INSTANCE.applyEnabled(false);
      return Unit.INSTANCE;
   }

   public final List getItems() {
      List list = farmingRouteSnapshot != null ? farmingRouteSnapshot.getLanes() : null;
      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      return list;
   }

   void applyEnabled(boolean flag, boolean flag2, boolean flag3) {
        FarmingMacroTasks.applyEnabled(this, flag, flag2, flag3);
    }

   public static void processFarmingMacroFeature(FarmingMacroFeature farmingMacroFeature, Integer intVal, int idx, Object obj) {
      if ((idx & 1) != 0) {
         intVal = null;
      }

      farmingMacroFeature.executeNativeIndex(intVal);
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      processFarmingMacroFeature(this, true, true, false, 4, null);
      enabled = false;
      if (this.getNoneOption() != FarmingMacroFeature.NoneOption.WAIT_REWARP) {
         boolean isReadyAux = this.isReadyAux();
         PestSwapSettings.INSTANCE.updateState();
         this.updateStateAux();
         farmingRouteLane = null;
         this.applyNoneOption(isReadyAux ? FarmingMacroFeature.NoneOption.REWARP : FarmingMacroFeature.NoneOption.FIND_LANE);
      }
   }

   public final boolean getShowHud() {
      return (Boolean)showHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   final void runNativeAction() {
      FarmSetup targetSetup = farmSetup;
      if (targetSetup != null) {
         FarmingPosition spawnPos = targetSetup.getFarmingPosition();
         if (spawnPos != null) {
            this.applyNoneOption(FarmingMacroFeature.NoneOption.SWITCHING_FARM);
            int targetPlot = PestVacuumController.INSTANCE.computeCount(WorldUtils.topCenterOf(spawnPos.getBlockPos()));
            if (targetPlot > 0 && !this.canHandleCount(targetPlot)) {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               int currentPlot = player != null ? PestVacuumController.INSTANCE.computeCount(player.position()) : 0;
               if (currentPlot != targetPlot) {
                  this.handleTeleportingTo(targetPlot);
                  return;
               }
            }

            processFarmingMacroFeature(this, null, 1, null);
         }
      }
   }

   void updateStateInitial() {
        FarmingMacroTasks.updateStateInitial(this);
    }

   void applyEnabled(boolean flag) {
      if (!flag) {
         this.applyNoneOption(FarmingMacroFeature.NoneOption.ROTATE);
      } else {
         farmingRouteLane = null;
         this.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
      }
   }

   public final boolean canHandleCount(int idx) {
      return this.resolveUnknownOptionForCount(idx) == FarmingMacroFeature.UnknownOption.BLACKLISTED;
   }


   MinMaxValue getSwitchDelay() {
      return (MinMaxValue)switchDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean isInactiveExtra() {
      return !INSTANCE.getHandlePests();
   }

   public final boolean isReadyPending() {
        return FarmingMacroTasks.isReadyPending(this);
    }

   int getPestCleanupTiming() {
      return ((Number)pestCleanupTimingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
   }

   public static final boolean isReadyCurrent() {
      return FarmingRouteStore.INSTANCE.isReadySecondary();
   }

   public static enum NoneOption {
      NONE,
      PREPARING_TOOL,
      FIND_LANE,
      ROTATE,
      MOVING,
      DROPDOWN,
      REWARP,
      WAIT_REWARP,
      SWAPPING_SETUP,
      RESTORING_SETUP,
      SWITCHING_FARM,
      RETURNING,
      SUSPENDED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }


   public static enum UnknownOption {
      UNKNOWN,
      ALLOWED,
      BLACKLISTED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

   }


   public static final class CountArrayHolder {
      public static final int[] countArray;
      public static final int[] countArrayPrimary;
      public static int count;

      static {
         if (getCount() != 0) {
            setCount(27);
         }

         int[] idxs = new int[FarmingMacroFeature.NoneOption.values().length];

         try {
            idxs[FarmingMacroFeature.NoneOption.NONE.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[FarmingMacroFeature.NoneOption.FIND_LANE.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         try {
            idxs[FarmingMacroFeature.NoneOption.ROTATE.ordinal()] = 3;
         } catch (NoSuchFieldError ex3) {
         }

         try {
            idxs[FarmingMacroFeature.NoneOption.MOVING.ordinal()] = 4;
         } catch (NoSuchFieldError ex4) {
         }

         try {
            idxs[FarmingMacroFeature.NoneOption.DROPDOWN.ordinal()] = 5;
         } catch (NoSuchFieldError ex5) {
         }

         try {
            idxs[FarmingMacroFeature.NoneOption.REWARP.ordinal()] = 6;
         } catch (NoSuchFieldError ex6) {
         }

         try {
            idxs[FarmingMacroFeature.NoneOption.WAIT_REWARP.ordinal()] = 7;
         } catch (NoSuchFieldError ex7) {
         }

         try {
            idxs[FarmingMacroFeature.NoneOption.PREPARING_TOOL.ordinal()] = 8;
         } catch (NoSuchFieldError ex8) {
         }

         try {
            idxs[FarmingMacroFeature.NoneOption.SWAPPING_SETUP.ordinal()] = 9;
         } catch (NoSuchFieldError ex9) {
         }

         try {
            idxs[FarmingMacroFeature.NoneOption.RESTORING_SETUP.ordinal()] = 10;
         } catch (NoSuchFieldError ex10) {
         }

         try {
            idxs[FarmingMacroFeature.NoneOption.SWITCHING_FARM.ordinal()] = 11;
         } catch (NoSuchFieldError ex11) {
         }

         try {
            idxs[FarmingMacroFeature.NoneOption.RETURNING.ordinal()] = 12;
         } catch (NoSuchFieldError ex12) {
         }

         try {
            idxs[FarmingMacroFeature.NoneOption.SUSPENDED.ordinal()] = 13;
         } catch (NoSuchFieldError ex13) {
         }

         countArray = idxs;
         idxs = new int[FarmSegmentType.values().length];

         try {
            idxs[FarmSegmentType.LANE.ordinal()] = 1;
         } catch (NoSuchFieldError ex14) {
         }

         try {
            idxs[FarmSegmentType.DROPDOWN.ordinal()] = 2;
         } catch (NoSuchFieldError ex15) {
         }

         try {
            idxs[FarmSegmentType.REWARP.ordinal()] = 3;
         } catch (NoSuchFieldError ex16) {
         }

         countArrayPrimary = idxs;
      }

      public static void setCount(int idx) {
         count = idx;
      }

      public static int getCount() {
         return count;
      }

   }

   public static final class FailedToRunRouteHolder implements MacroTravelTask {
      public final RunRouteAction failedToRunRoute = new RunRouteAction(FarmingMacroFeature.INSTANCE.getTargetLocation());
      public boolean enabled;

      @Override
      public void start(Function0 action, Function1 callback) {
         this.failedToRunRoute.start(((Function0)() -> FarmingMacroFeature.FailedToRunRouteHolder.onFailedToRunRouteHolder(this, callback, action)), callback);
      }

      @Override
      public void cancel() {
         this.enabled = true;
         this.failedToRunRoute.cancel();
      }

      public static final boolean isReady() {
         return (Boolean)FarmingMacroFeature.INSTANCE.getOverlayHud().getPredicate().invoke();
      }

      public static final Unit onFailedToRunRouteHolder(FarmingMacroFeature.FailedToRunRouteHolder failedToRunRouteHolder, Function1 callback) {
         if (!failedToRunRouteHolder.enabled) {
            callback.invoke("Unable to find your farms");
         }

         return Unit.INSTANCE;
      }

      public static final Unit onFailedToRunRouteHolderAlt(FarmingMacroFeature.FailedToRunRouteHolder failedToRunRouteHolder, Function0 action) {
         if (!failedToRunRouteHolder.enabled) {
            action.invoke();
         }

         return Unit.INSTANCE;
      }

      private static final Unit onFailedToRunRouteHolder(FarmingMacroFeature.FailedToRunRouteHolder failedToRunRouteHolder, Function1 callback, Function0 action) {
         TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            ((kotlin.jvm.functions.Function0) FarmingMacroFeature.FailedToRunRouteHolder::isReady),
            DurationKt.toDuration(30, DurationUnit.SECONDS),
            ((kotlin.jvm.functions.Function0) () -> FarmingMacroFeature.FailedToRunRouteHolder.onFailedToRunRouteHolder(failedToRunRouteHolder, callback)),
            ((kotlin.jvm.functions.Function0) () -> FarmingMacroFeature.FailedToRunRouteHolder.onFailedToRunRouteHolderAlt(failedToRunRouteHolder, action))
         );
         return Unit.INSTANCE;
      }

}




   public final static class CobwebFailsafe implements FailsafeDetector {
      public static final FarmingMacroFeature.CobwebFailsafe INSTANCE = new FarmingMacroFeature.CobwebFailsafe();
      public static final String COBWEB_INTERSECTION = "Cobweb Intersection";
      public static final boolean ENABLED = true;
      public static final CooldownTimer context = new CooldownTimer(
         DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(50, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(250, DurationUnit.MILLISECONDS),
         null
      );
      public static boolean enabled;

      @Override
      public String getFailsafeName() {
         return COBWEB_INTERSECTION;
      }

      public static final boolean matchesFunction(Function1 callback, Object obj) {
         return (Boolean)callback.invoke(obj);
      }


      @Override
      public void triggerFailsafe(Object obj) {
         FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 100, obj);
      }

      @Override
      public void resetDetector() {
         enabled = false;
      }

      private boolean isReady() {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return false;
         } else {
            LocalPlayer player2 = player;
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level != null) {
               Stream blockStates = level.getBlockStates(player2.getBoundingBox());
               if (blockStates != null) {
                  final kotlin.jvm.functions.Function1 captured1 = blockState -> FarmingMacroFeature.CobwebFailsafe.matchesBlockState((BlockState) blockState);
                  return blockStates.anyMatch(((java.util.function.Predicate) arg -> FarmingMacroFeature.CobwebFailsafe.matchesFunction(captured1, arg)));
               }
            }

            return false;
         }
      }

      @Override
      public boolean getEnabled() {
         return ENABLED;
      }

      public static final boolean matchesBlockState(BlockState blockState) {
         return blockState.is(Blocks.COBWEB);
      }


      public final boolean isReadyPrimary() {
         if (enabled) {
            if (!CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
               return false;
            } else {
               enabled = false;
               if (this.isReady()) {
                  this.triggerFailsafe(MapsKt.mapOf(TuplesKt.to("position", NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position()))));
               }

               return false;
            }
         } else if (!this.isReady()) {
            return false;
         } else {
            NebulaChatLogger.processText("Cobweb intersection detected!");
            enabled = true;
            context.reset();
            return true;
         }
      }
   }

   public final static class DirtBlockFailsafe implements FailsafeDetector {
      public static final FarmingMacroFeature.DirtBlockFailsafe INSTANCE = new FarmingMacroFeature.DirtBlockFailsafe();
      public static final String DIRT = "Dirt";
      public static final boolean ENABLED = true;
      public static final HashSet seenSet = new HashSet();

      @Override
      public String getFailsafeName() {
         return DIRT;
      }


      @Override
      public void triggerFailsafe(Object obj) {
         FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 100, obj);
      }

      @Override
      public void resetDetector() {
         seenSet.clear();
      }

      @Override
      public boolean getEnabled() {
         return ENABLED;
      }

      @Subscribe
      public final void onStart(ClientTickEvent.Start start) {
         if (FarmingMacroFeature.INSTANCE.isReadyPending()) {
            AABB bounds = MinecraftAccessor.getPlayer().getBoundingBox().inflate(0.1, 0.0, 0.1);
            BlockPos pos = BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ);
            BlockPos pos2 = BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ);
            Iterable iterable = BlockPos.betweenClosed(pos, pos2);
            Iterator it = iterable.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {

               Object item = it.next();
               BlockPos pos3 = (BlockPos)item;
               if (!seenSet.contains(pos3) && WorldUtils.getBlockStateOrCached(pos3).is(Blocks.DIRT) && INSTANCE.canHandleBlockPos(pos3)) {
                  obj = item;
                  break;
               }
            }

            if (obj != null) {
               obj = ((BlockPos)obj).immutable();
               if (obj != null) {
                  BlockPos pos4 = ((BlockPos)(obj));
                  seenSet.add(pos4);
                  this.triggerFailsafe(MapsKt.mapOf(TuplesKt.to("dirt", pos4.toShortString())));
                  return;
               }
            }
         }
      }

      private boolean canHandleBlockPos(BlockPos pos) {
         Iterable items2 = FarmingMacroFeature.INSTANCE.getItems();
         boolean flag;
         if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
            flag = false;
         } else {
            Iterator it = items2.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               FarmingRouteLane farmingRouteLane2 = (FarmingRouteLane)obj;
               if (farmingRouteLane2.getLaneBlocks().contains(pos.below()) || farmingRouteLane2.getLaneBlocks().contains(pos.below(2))) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      }

   }

   public final static class InvalidSpawnFailsafe implements FailsafeDetector {
      public static final FarmingMacroFeature.InvalidSpawnFailsafe INSTANCE = new FarmingMacroFeature.InvalidSpawnFailsafe();
      public static final String INVALID_SPAWN = "Invalid Spawn";
      public static final boolean ENABLED = true;

      @Override
      public String getFailsafeName() {
         return INVALID_SPAWN;
      }


      @Override
      public void triggerFailsafe(Object obj) {
         FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 100, obj);
      }

      @Override
      public void resetDetector() {
      }

      @Override
      public boolean getEnabled() {
         return ENABLED;
      }

   }
}
