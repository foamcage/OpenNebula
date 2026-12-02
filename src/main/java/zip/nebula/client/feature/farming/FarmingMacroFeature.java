package zip.nebula.client.feature.farming;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import java.util.HashSet;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.GridIntArraySetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.macro.FarmingMacroController;
import zip.nebula.client.feature.farming.macro.FarmingMacroSettingsInit;
import zip.nebula.client.feature.farming.macro.FarmingMacroStateHelper;
import zip.nebula.client.feature.farming.macro.FarmingReturnRouteTask;
import zip.nebula.client.feature.farming.macro.JacobSContestFeature;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingRouteLane;
import zip.nebula.client.feature.farming.route.FarmingRouteSnapshot;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.module.farming.FarmingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;

@SuppressWarnings({"rawtypes", "unchecked"})
public final class FarmingMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final FarmingMacroFeature INSTANCE = new FarmingMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = FarmingMacroSettingsInit.createDelegatedProperties();
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
    public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "General", null, 2, null);
    public static final SettingCategory visitorsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Visitors", null, 2, null);
    public static final SettingCategory pestsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Pests", null, 2, null);
    public static final SettingCategory displayCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Display", null, 2, null);
    public static final KeybindSetting context = FarmingMacroSettingsInit.createToggleKeybind(generalCategory, INSTANCE.getMacroName());
    public static final RangeSliderSetting switchDelaySetting = FarmingMacroSettingsInit.createSwitchDelaySetting(generalCategory);
    public static final MacroTravelSettings macroTravel;
    public static final ToggleSetting handleVisitorsSetting = SettingCategory.invokeWithDefaults(visitorsCategory, true, "Handle Visitors", "Visitor handling is reserved for setup farming", null, null, 24, null);
    public static final ToggleSetting visitorsDuringContestSetting = FarmingMacroSettingsInit.createVisitorsDuringContestSetting(visitorsCategory);
    public static final ToggleSetting handlePestsSetting = SettingCategory.invokeWithDefaults(pestsCategory, true, "Handle Pests", null, null, null, 28, null);
    public static final ToggleSetting cleanPestsOnPathSetting = FarmingMacroSettingsInit.createCleanPestsOnPathSetting(pestsCategory);
    public static final SliderSetting pathPestFovSetting = FarmingMacroSettingsInit.createPathPestFovSetting(pestsCategory);
    public static final DropdownSetting pestCleanupTimingDelegate;
    public static final DropdownSetting contestPestCleanupTimingDelegate;
    public static final SliderSetting pestThresholdSetting = FarmingMacroSettingsInit.createPestThresholdSetting(pestsCategory);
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

    static {
        macroTravel = FarmingMacroSettingsInit.createTravelSettings(INSTANCE);
        pestCleanupTimingDelegate = SettingCategory.invokeWithDefaultsExtra(pestsCategory, 0, "Pest Cleanup Timing", null, new String[]{"At End Of Farm", "Immediately"}, null, null, 52, null);
        contestPestCleanupTimingDelegate = FarmingMacroSettingsInit.createContestPestCleanupTiming(pestsCategory);
        pestSpawnsDelegate = SettingCategory.invokeWithDefaultsExtra(pestsCategory, 0, "Pest Spawns", null, new String[]{"Disabled", "More (Sprayonator)", "Fewer (Repellent)"}, null, null, 52, null);
        contextPrimary = FarmingMacroSettingsInit.createPlotBlacklistSetting(pestsCategory);
        showHudDelegate = SettingCategory.invokeWithDefaults(displayCategory, true, "Show Stats HUD", null, null, null, 28, null);
        items = FarmingMacroSettingsInit.createHudPanelEntries(INSTANCE);
        renderFarmingNodesDelegate = SettingCategory.invokeWithDefaults(displayCategory, true, "Render Farming Nodes", null, null, null, 28, null);
        farmingReturnBack = new WarpRoute("Farming Return Back", "garden", SkyBlockProfileTracker.Stage.GARDEN, CollectionsKt.emptyList());
        contextSecondary = FarmingMacroSettingsInit.createOverlayRequirement();
        itemsPrimary = FarmingMacroSettingsInit.createCustomFailsafes();
        rewarps = INSTANCE.getSessionStats().getText("Rewarps");
        bPS = INSTANCE.getSessionStats().getText("BPS");
        uiState = ComposeStateUtils.mutableStateOf(NoneOption.NONE);
        contextFallback = new CooldownTimer(KotlinStdlib.durationZero());
        contextExtra = new CooldownTimer(KotlinStdlib.durationZero());
        contextAux = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS), KotlinStdlib.durationZero(), DurationKt.toDuration(3, DurationUnit.SECONDS), null);
        contextNext = new CooldownTimer(DurationKt.toDuration(165, DurationUnit.MILLISECONDS), KotlinStdlib.durationZero(), DurationKt.toDuration(180, DurationUnit.MILLISECONDS), null);
        contextAlt = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
        contextActive = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
        contextCached = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS), KotlinStdlib.durationZero(), DurationKt.toDuration(10, DurationUnit.SECONDS), null);
        contextPending = new CooldownTimer(DurationKt.toDuration(8, DurationUnit.SECONDS));
        contextCurrent = FarmingMacroSettingsInit.createCompactorTimer();
        itemsSecondary = FarmingMacroSettingsInit.createSubTasks();
        count = -1;
        itemsFallback = FarmingMacroSettingsInit.createRebootMessages();
    }

    public FarmingMacroFeature() {
        super("Farming Macro", FarmingModule.INSTANCE, null, 0L, 12, null);
    }

    public String computeLabel(FarmingRouteLane lane) {
        return FarmingMacroTasks.computeLabel(this, lane);
    }

    public static final Unit runCallback() {
        INSTANCE.applyEnabled(true);
        return Unit.INSTANCE;
    }

    public boolean isReady() {
        return FarmingMacroTasks.isReady(this);
    }

    public static final Unit runCallbackPrimary() {
        INSTANCE.applyEnabled(true);
        return Unit.INSTANCE;
    }

    public static final Unit onIndex(Integer intVal, FarmSetup setup, String str) {
        return FarmingMacroTasks.onIndex(intVal, setup, str);
    }

    public final MacroStatsTracker.NamedEntry getBPS() {
        return bPS;
    }

    public boolean canHandleLabel(String str) {
        return FarmingMacroStateHelper.reportErrorAndFalse(this, str);
    }

    public boolean canHandleFarmingRouteLane(FarmingRouteLane lane, Vec3 pos) {
        return lane.resolveDistanceForVec(pos) >= 1.0;
    }

    public boolean isReadyPrimary() {
        return FarmingMacroStateHelper.holdSneakWhileFlying();
    }

    @Subscribe
    public final void onFailsafeTriggerEvent(FailsafeTriggerEvent event) {
        FarmingMacroStateHelper.handleFailsafeTrigger(this, event);
    }

    public final int[] getCountArray() {
        return (int[]) contextPrimary.getValue();
    }

    public final void executeNativeIndex(Integer intVal) {
        FarmingMacroController.executeNativeIndex(this, intVal);
    }

    public int getContestPestCleanupTiming() {
        return ((Number) contestPestCleanupTimingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue();
    }

    public void setUiState(NoneOption noneOption) {
        uiState.setValue(noneOption);
    }

    public static final Unit runCallbackSecondary() {
        INSTANCE.applyEnabled(false);
        return Unit.INSTANCE;
    }

    @Override
    public void onFullPause() {
        FarmingMacroController.onFullPause(this);
    }

    public static final Unit resolveVisitorsServed() {
        return FarmingMacroStateHelper.onVisitorsServed();
    }

    @Override
    public void resetTransientState() {
        FarmingMacroStateHelper.resetTransientState(this);
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return new FarmingReturnRouteTask();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return contextSecondary;
    }

    @Override
    public boolean isBusy() {
        return FarmingMacroController.isBusy(this);
    }

    public String computeLabelPrimary(FarmingRouteLane lane) {
        return FarmingMacroTasks.computeLabelPrimary(this, lane);
    }

    public void applySkyblockCropType(SkyblockCropType cropType) {
        FarmingMacroStateHelper.prepareCropTool(this, cropType);
    }

    public final SkyblockCropType getSkyblockCropType() {
        FarmSetup setup = farmingRouteSnapshot != null ? farmingRouteSnapshot.getSetup() : null;
        return setup != null ? setup.getFarmType() : null;
    }

    public void updateState() {
        FarmingMacroController.completeRewarp(this);
    }

    public static final Unit runCallbackExtra() {
        return FarmingMacroStateHelper.onVisitorsFailed();
    }

    public final boolean getHandlePests() {
        return (Boolean) handlePestsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public final int getPestSpawns() {
        return ((Number) pestSpawnsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9])).intValue();
    }

    public void updateStatePrimary() {
        FarmingMacroTasks.updateStatePrimary(this);
    }

    public final void setEnabledPrimary(boolean flag) {
        enabledPrimary = flag;
    }

    public void handleTeleportingTo(int idx) {
        FarmingMacroController.handleTeleportingTo(this, idx);
    }

    @Override
    public void onDisable() {
        FarmingMacroStateHelper.onDisable(this);
    }

    public boolean isReadySecondary() {
        return FarmingMacroTasks.isReadySecondary(this);
    }

    public void applyFarmingInput(FarmingInput input, boolean flag) {
        FarmingMacroTasks.applyFarmingInput(this, input, flag);
    }

    public void updateStateSecondary() {
        FarmingMacroTasks.updateStateSecondary(this);
    }

    public void updateStateFallback() {
        FarmingMacroTasks.updateStateFallback(this);
    }

    public final void applyCount(int idx) {
        FarmingMacroController.blacklistPlotIfUnknown(this, idx);
    }

    public Number getPathPestFov() {
        return (Number) pathPestFovSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public boolean canHandleFarmingInput(FarmingInput input) {
        return FarmingMacroTasks.canHandleFarmingInput(this, input);
    }

    @Override
    public List getCustomFailsafes() {
        return itemsPrimary;
    }

    @Override
    public boolean shouldReturnBack() {
        return FarmingMacroTasks.shouldReturnBack(this);
    }

    public void updateStateExtra() {
        FarmingMacroController.handleRewarpStep(this);
    }

    public void updateStateAux() {
        FarmingMacroStateHelper.clearPendingSwitch();
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return context;
    }

    public void updateStateNext() {
        FarmingMacroController.handlePendingPlotTeleport(this);
    }

    public void updateStateAlt() {
        FarmingMacroTasks.updateStateAlt(this);
    }

    @Override
    public boolean onEnable() {
        return FarmingMacroController.onEnable(this);
    }

    public final String getLabel() {
        return NebulaRuntime.resolveTextAlt(this.getNoneOption().name());
    }

    public final UnknownOption resolveUnknownOptionForCount(int idx) {
        return FarmingMacroTasks.resolveUnknownOptionForCount(this, idx);
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        FarmingMacroController.onKeybindPre(this);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        FarmingMacroTasks.onReceive(this, receive);
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return farmingReturnBack;
    }

    public Vec3 computeVec(FarmingRouteSnapshot snapshot) {
        return FarmingMacroTasks.computeVec(this, snapshot);
    }

    public void applyTimestamp(long duration) {
        FarmingMacroStateHelper.extendDelayTimer(duration);
    }

    @Override
    public void onSchedulerBreakStart() {
        // Pausing state and subtask teardown are handled in onFullPause().
    }

    public boolean isReadyAux() {
        return FarmingMacroStateHelper.isSwappingOrSwitching(this.getNoneOption());
    }

    public void updateStateActive() {
        FarmingMacroTasks.updateStateActive(this);
    }

    public final boolean getRenderFarmingNodes() {
        return (Boolean) renderFarmingNodesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    public FarmSetup resolveFarmSetupForVec(Vec3 pos) {
        return FarmingMacroTasks.resolveFarmSetupForVec(this, pos);
    }

    public void applyNoneOption(NoneOption noneOption) {
        FarmingMacroStateHelper.transitionState(this, noneOption);
    }

    public Runnable resolveTaskForFunction(Function0 action) {
        return () -> FarmingMacroController.runAfterPestExchange(action);
    }

    public void applyLabel(String str) {
        FarmingMacroTasks.applyLabel(this, str);
    }

    public static final void processFarmingMacroFeature(FarmingMacroFeature self, String str) {
        self.applyLabelPrimary(str);
    }

    @Override
    public boolean isInCriticalAction() {
        return this.getNoneOption() == NoneOption.MOVING;
    }

    @Override
    public List getFeatureSettings() {
        return items;
    }

    public void applyFarmSetup(FarmSetup setup) {
        FarmingMacroStateHelper.activateFarmSetup(this, setup);
    }

    public NoneOption getNoneOption() {
        return this.getUiState();
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return macroTravel;
    }

    public boolean getHandleVisitors() {
        return (Boolean) handleVisitorsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final void applyFarmSetupPrimary(FarmSetup setup) {
        FarmingMacroTasks.applyFarmSetupPrimary(this, setup);
    }

    public static final void updateStatePending() {
        INSTANCE.applyEnabled(false);
    }

    public static final void processFarmingMacroFeature(FarmingMacroFeature self) {
        self.updateState();
    }

    public static void processFarmingMacroFeature(FarmingMacroFeature self, FarmingInput input, boolean flag, int mask, Object obj) {
        self.applyFarmingInput(input, (mask & 2) == 0 && flag);
    }

    public void applyBlockPos(BlockPos pos) {
        FarmingMacroTasks.applyBlockPos(this, pos);
    }

    public Vec3 computeVecPrimary(FarmingRouteSnapshot snapshot) {
        return FarmingMacroTasks.computeVecPrimary(this, snapshot);
    }

    public boolean getCleanPestsOnPath() {
        return (Boolean) cleanPestsOnPathSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        FarmingMacroTasks.onStart(this, start);
    }

    public final SettingCategory getPestsCategory() {
        return pestsCategory;
    }

    public Number getPestThreshold() {
        return (Number) pestThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public void applyContext(PestVacuumController.Settings settings) {
        FarmingMacroController.swapSetupForPests(this, settings);
    }

    public long getTimestamp() {
        return FarmingMacroStateHelper.randomSwitchDelay((MinMaxValue) switchDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]));
    }

    public void applyVec(Vec3 targetVec, boolean far) {
        FarmingMacroController.travelToRoute(this, targetVec, far);
    }

    public void applyNoneOption(JacobSContestFeature.FarmSwitch farmSwitch, String reason) {
        FarmingMacroController.switchFarmForContest(this, farmSwitch, reason);
    }

    public NoneOption getUiState() {
        return (NoneOption) ((State) uiState).getValue();
    }

    public boolean getVisitorsDuringContest() {
        return (Boolean) visitorsDuringContestSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public static void processFarmingMacroFeature(FarmingMacroFeature self, boolean clear, boolean flag2, boolean resetAtk, int mask, Object obj) {
        self.applyEnabled(clear, flag2, (mask & 4) != 0 || resetAtk);
    }

    public static final Unit runCallbackNext() {
        INSTANCE.applyEnabled(false);
        return Unit.INSTANCE;
    }

    public void applyLabelPrimary(String str) {
        FarmingMacroStateHelper.failMacroWithError(this, str);
    }

    public long computeTimestamp(FarmingRouteLane lane) {
        return FarmingMacroStateHelper.computeLaneTimeout(lane);
    }

    public final boolean isReadyCached() {
        return FarmingMacroStateHelper.isPlayerOnCurrentRoute();
    }

    public void updateStateCurrent() {
        FarmingMacroController.syncGardenSpawnOrAdvance(this);
    }

    public static final Unit onLabelPrimary(String str) {
        return FarmingMacroStateHelper.onCompactorFailure(str);
    }

    public final List getItems() {
        List lanes = farmingRouteSnapshot != null ? farmingRouteSnapshot.getLanes() : null;
        return lanes != null ? lanes : CollectionsKt.emptyList();
    }

    public void applyEnabled(boolean flag, boolean flag2, boolean flag3) {
        FarmingMacroTasks.applyEnabled(this, flag, flag2, flag3);
    }

    public static void processFarmingMacroFeature(FarmingMacroFeature self, Integer intVal, int mask, Object obj) {
        self.executeNativeIndex((mask & 1) != 0 ? null : intVal);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent event) {
        FarmingMacroController.onWorldChange(this);
    }

    public final boolean getShowHud() {
        return (Boolean) showHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public final void runNativeAction() {
        FarmingMacroController.startFarmSwitchTravel(this);
    }

    public void updateStateInitial() {
        FarmingMacroTasks.updateStateInitial(this);
    }

    public void applyEnabled(boolean rewarp) {
        FarmingMacroStateHelper.resumeOrRewarp(this, rewarp);
    }

    public final boolean canHandleCount(int idx) {
        return this.resolveUnknownOptionForCount(idx) == UnknownOption.BLACKLISTED;
    }

    public final boolean isReadyPending() {
        return FarmingMacroTasks.isReadyPending(this);
    }

    public int getPestCleanupTiming() {
        return ((Number) pestCleanupTimingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
    }

    public enum NoneOption {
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

    public enum UnknownOption {
        UNKNOWN,
        ALLOWED,
        BLACKLISTED;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries getEntries() {
            return ENTRIES;
        }
    }

    public static final class CobwebFailsafe implements FailsafeDetector {
        public static final CobwebFailsafe INSTANCE = new CobwebFailsafe();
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

        @Override
        public void triggerFailsafe(Object obj) {
            FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 100, obj);
        }

        @Override
        public void resetDetector() {
            enabled = false;
        }

        @Override
        public boolean getEnabled() {
            return ENABLED;
        }

        public final boolean isReadyPrimary() {
            return FarmingMacroStateHelper.tickCobwebFailsafe(this);
        }
    }

    public static final class DirtBlockFailsafe implements FailsafeDetector {
        public static final DirtBlockFailsafe INSTANCE = new DirtBlockFailsafe();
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
            FarmingMacroController.checkDirtBlockFailsafe(this, seenSet);
        }
    }

    public static final class InvalidSpawnFailsafe implements FailsafeDetector {
        public static final InvalidSpawnFailsafe INSTANCE = new InvalidSpawnFailsafe();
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
