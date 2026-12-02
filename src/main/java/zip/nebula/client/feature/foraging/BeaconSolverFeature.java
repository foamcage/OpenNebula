package zip.nebula.client.feature.foraging;

import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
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

public final class BeaconSolverFeature extends SubTaskBase implements FeatureBase {
    public static final BeaconSolverFeature INSTANCE = new BeaconSolverFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(BeaconSolverFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(BeaconSolverFeature.class, "clickDelay", "getClickDelay()Lzip/nebula/client/config/setting/MinMaxValue;", 0)
    };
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
        (Function0) BeaconSolverFeature::isInactive,
        null,
        320,
        null
    );
    public static SkyblockBeaconLocation currentSkyblockBeaconLocation = SkyblockBeaconLocation.MOONGLADE;
    public static TaskHolder taskHolder;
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
    public static TravelOption currentTravelOption = TravelOption.TRAVEL;

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.isRunning()) {
            pollBeaconAvailability();
            return;
        }
        switch (currentTravelOption) {
            case TRAVEL, CLOSER, RETURN -> {
            }
            case OPENING -> {
                if (KotlinStdlib.durationCompare(context.getElapsedDuration(), TIMESTAMP_PRIMARY) > 0) {
                    failBeaconVisit("Couldn't open Tune Frequency");
                }
            }
            case TUNING -> tickTuningPhase();
            case CHECK -> tickCheckPhase();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (!this.isRunning()) {
            tryStartManualSolver(inventoryOpened);
            return;
        }
        if (currentTravelOption != TravelOption.OPENING
            && currentTravelOption != TravelOption.TUNING
            && currentTravelOption != TravelOption.CHECK) {
            return;
        }
        BeaconTunerSolver.FunctionHolder callbacks = new BeaconTunerSolver.FunctionHolder(
            () -> computeTimestamp(this),
            (Function1) won -> {
                processBeaconSolverFeature(this, ((Boolean) won).booleanValue());
                return Unit.INSTANCE;
            },
            (Function1) title -> onLabelSecondary((String) title)
        );
        if (BeaconTunerSolver.INSTANCE.canHandleLabel(
            inventoryOpened.getInventory().getText(),
            inventoryOpened.getInventory().getCount(),
            callbacks
        ) && currentTravelOption != TravelOption.TUNING) {
            transitionPhase(TravelOption.TUNING);
        }
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        tickCounterPrimary = 0;
        startedAt = Instant.Companion.getDISTANT_PAST();
        tickCounterSecondary = 0;
        enabledSecondary = false;
    }

    @Subscribe
    public final void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
        if (pauseChanged.getPreviousReason() == MacroInterruptType.BEACON) {
            this.stopIfRunning();
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (this.isRunning()) {
            finishTaskAndNotify();
        }
    }

    @Override
    public void stopTask() {
        if (!this.isRunning()) {
            return;
        }
        this.setRunning(false);
        if (currentTravelOption == TravelOption.TRAVEL
            || currentTravelOption == TravelOption.CLOSER
            || currentTravelOption == TravelOption.RETURN) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        taskHolder = null;
        BeaconMenuOpener.INSTANCE.updateStateExtra();
        if (BeaconTunerSolver.INSTANCE.isEnabled()) {
            BeaconTunerSolver.INSTANCE.updateStatePrimary();
        } else if (currentTravelOption == TravelOption.OPENING || currentTravelOption == TravelOption.TUNING) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
        super.stopTask();
    }

    @Override
    public void startTask(Object location, Object holder) {
        this.executeNativeSkyblockBeaconLocation((SkyblockBeaconLocation) location, (TaskHolder) holder);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return execute;
    }

    public void executeNativeSkyblockBeaconLocation(SkyblockBeaconLocation beaconLocation, TaskHolder holder) {
        this.stopTask();
        currentSkyblockBeaconLocation = beaconLocation;
        taskHolder = holder;
        this.setRunning(true);
        LocalPlayer player = MinecraftAccessor.getPlayer();
        vec = player != null ? player.position() : null;
        blockPos = beaconLocation.getBlockPos();
        tickCounter = 0;
        enabled = false;
        enabledPrimary = false;
        NebulaChatLogger.processText("Beacon Solver", "The " + beaconLocation.getLabel() + " is ready, going to tune it");
        startTravelToBeacon();
    }

    public final String resolveTuningThe() {
        return this.isRunning() ? "Tuning the " + currentSkyblockBeaconLocation.getLabel() : null;
    }

    private void pollBeaconAvailability() {
        if (!this.getEnabled()
            || MacroLifecycleManager.INSTANCE.getActiveMacro() != ForagingMacroFeature.INSTANCE
            || !ForagingMacroFeature.INSTANCE.isForaging()) {
            return;
        }
        SkyblockBeaconLocation beacon = SkyblockBeaconLocation.Companion.getSkyblockBeaconLocation();
        if (beacon == null) {
            return;
        }
        if (beacon.getItems() == null) {
            warnMissingTabWidget(beacon);
            return;
        }
        tickCounterSecondary = 0;
        String status = beacon.getLabelAlt();
        if (status == null || !StringsKt.equals(status, "AVAILABLE", true) || System.INSTANCE.now().compareTo(startedAt) < 0) {
            return;
        }
        if (!canInterruptForagingNow()) {
            return;
        }
        ForagingMacroFeature.INSTANCE.pause(MacroInterruptType.BEACON);
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        this.executeNativeSkyblockBeaconLocation(beacon, new TaskHolder(BeaconSolverFeature::updateStateFallback));
    }

    private static boolean canInterruptForagingNow() {
        if (ForagingMacroFeature.INSTANCE.isPaused()
            || !ForagingMacroFeature.INSTANCE.shouldReturnBack()
            || HotbarSwapManager.INSTANCE.isState()
            || PathfindingEngine.INSTANCE.shouldPathfindingEngineFast()) {
            return false;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return player != null && player.onGround() && MinecraftAccessor.getInstance().gui.screen() == null;
    }

    private void warnMissingTabWidget(SkyblockBeaconLocation beacon) {
        if (enabledSecondary || !SkyBlockProfileTracker.INSTANCE.isFallbackActive()) {
            return;
        }
        tickCounterSecondary++;
        if (tickCounterSecondary >= 200) {
            enabledSecondary = true;
            NebulaChatLogger.processTextPrimary(
                "Beacon Solver",
                "Add the " + beacon.getLabel() + " widget to your tab list (/tab), it says when the beacon can be tuned."
            );
        }
    }

    private void tryStartManualSolver(InventoryEvent.InventoryOpened inventoryOpened) {
        if (!this.getEnabled() || !Objects.equals(StringsKt.trim(inventoryOpened.getInventory().getText()).toString(), "Tune Frequency")) {
            return;
        }
        BeaconTunerSolver.FunctionHolder callbacks = new BeaconTunerSolver.FunctionHolder(
            () -> computeTimestamp(this),
            (Function1) won -> resolveBeaconSolver(((Boolean) won).booleanValue()),
            (Function1) title -> onLabel((String) title)
        );
        if (BeaconTunerSolver.INSTANCE.canHandleLabel(inventoryOpened.getInventory().getText(), inventoryOpened.getInventory().getCount(), callbacks)) {
            NebulaChatLogger.processText("Beacon Solver", "Playing Tune Frequency");
        }
    }

    private void startTravelToBeacon() {
        transitionPhase(TravelOption.TRAVEL);
        BlockPos targetPos = blockPos != null ? blockPos : currentSkyblockBeaconLocation.getBlockPosAlt();
        if (BeaconMenuOpener.INSTANCE.canHandleBlockPos(targetPos)) {
            verifyBeaconInRange();
            return;
        }
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(targetPos);
        MacroTravelSettings travelConfig = ForagingMacroFeature.INSTANCE.getTravelConfig();
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            travelConfig,
            new PathfindingEngine.Settings(
                BeaconSolverFeature::updateStateAlt,
                (Function1) reason -> onLabelFallback((String) reason),
                3.0,
                Vec3.atCenterOf(targetPos),
                false
            ),
            null,
            8,
            null
        );
    }

    private void verifyBeaconInRange() {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        BlockPos resolvedPos = currentSkyblockBeaconLocation.getBlockPos();
        if (resolvedPos == null) {
            failBeaconVisit("No beacon block around the " + currentSkyblockBeaconLocation.getLabel() + "'s spot");
            return;
        }
        if (!Objects.equals(resolvedPos, blockPos)) {
            NebulaChatLogger.logText("Beacon Solver", "Beacon block at " + resolvedPos.toShortString());
        }
        blockPos = resolvedPos;
        if (BeaconMenuOpener.INSTANCE.canHandleBlockPos(resolvedPos)) {
            openTuneFrequencyMenu();
            return;
        }
        tickCounter++;
        if (tickCounter >= 2) {
            failBeaconVisit("Couldn't get within reach of the " + currentSkyblockBeaconLocation.getLabel());
        } else {
            startTravelToBeacon();
        }
    }

    private void openTuneFrequencyMenu() {
        if (blockPos == null) {
            failBeaconVisit("Lost the beacon block");
            return;
        }
        BlockPos pos = blockPos;
        transitionPhase(TravelOption.OPENING);
        BeaconMenuOpener.INSTANCE.applyBlockPos(
            pos,
            "Tune Frequency",
            () -> computeTimestamp(this),
            enabled ? 3 : 1,
            (Function1) err -> onBlockPos(pos, (String) err)
        );
    }

    private void walkCloserToBeacon(BlockPos pos) {
        enabled = true;
        transitionPhase(TravelOption.CLOSER);
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(pos),
            null,
            new PathfindingEngine.Settings(
                BeaconSolverFeature::updateStateAux,
                (Function1) err -> onLabelExtra((String) err),
                1.5,
                Vec3.atCenterOf(pos),
                false
            ),
            null,
            10,
            null
        );
    }

    private void tickTuningPhase() {
        if (!BeaconTunerSolver.INSTANCE.isEnabled()) {
            enterCheckPhase(false);
            return;
        }
        String status = currentSkyblockBeaconLocation.getLabelAlt();
        if (status != null && !StringsKt.equals(status, "AVAILABLE", true)) {
            BeaconTunerSolver.INSTANCE.updateStatePrimary();
            completeBeaconTuning();
            return;
        }
        if (KotlinStdlib.durationCompare(context.getElapsedDuration(), TIMESTAMP_SECONDARY) >= 0) {
            BeaconTunerSolver.INSTANCE.updateStatePrimary();
            long minutes = KotlinReflectBridge.Duration_getInWholeMinutes_impl(TIMESTAMP_SECONDARY);
            failBeaconVisit("Couldn't tune the " + currentSkyblockBeaconLocation.getLabel() + " in " + minutes + " minutes");
        }
    }

    private void tickCheckPhase() {
        String status = currentSkyblockBeaconLocation.getLabelAlt();
        if (status != null && !StringsKt.equals(status, "AVAILABLE", true)) {
            completeBeaconTuning();
            return;
        }
        if (KotlinStdlib.durationCompare(context.getElapsedDuration(), TIMESTAMP_FALLBACK) >= 0) {
            if (status == null && enabledPrimary) {
                completeBeaconTuning();
            } else {
                failBeaconVisit("The " + currentSkyblockBeaconLocation.getLabel() + " still isn't tuned");
            }
        }
    }

    private void enterCheckPhase(boolean closedInTime) {
        if (this.isRunning() && currentTravelOption == TravelOption.TUNING) {
            enabledPrimary = closedInTime;
            transitionPhase(TravelOption.CHECK);
        }
    }

    private void completeBeaconTuning() {
        tickCounterPrimary = 0;
        NebulaChatLogger.processText("Beacon Solver", "Tuned the " + currentSkyblockBeaconLocation.getLabel());
        returnToSavedForagingSpot();
    }

    private void failBeaconVisit(String reason) {
        tickCounterPrimary++;
        if (tickCounterPrimary >= 3) {
            startedAt = Instant.Companion.getDISTANT_FUTURE();
            NebulaChatLogger.processTextPrimary("Beacon Solver", reason + ". That's 3 failed visits in a row, no more until the macro restarts.");
        } else {
            startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), TIMESTAMP);
            long minutes = KotlinReflectBridge.Duration_getInWholeMinutes_impl(TIMESTAMP);
            NebulaChatLogger.processTextPrimary("Beacon Solver", reason + ", trying again in " + minutes + " minutes.");
        }
        returnToSavedForagingSpot();
    }

    private void returnToSavedForagingSpot() {
        BeaconMenuOpener.INSTANCE.updateStateExtra();
        BeaconTunerSolver.INSTANCE.updateStatePrimary();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        transitionPhase(TravelOption.RETURN);
        Vec3 savedPos = vec;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (ForagingMacroFeature.INSTANCE.isReadyCached() && savedPos != null && player != null && player.position().distanceTo(savedPos) > 1.5) {
            PathfindingEngine.handlePathfindingEngineExtra(
                PathfindingEngine.INSTANCE,
                SpatialTargetFactory.fromVec3(savedPos),
                ForagingMacroFeature.INSTANCE.getTravelConfig(),
                new PathfindingEngine.Settings(
                    BeaconSolverFeature::updateStateCurrent,
                    (Function1) err -> onLabelPrimary((String) err),
                    1.5
                ),
                null,
                8,
                null
            );
        } else {
            finishTaskAndNotify();
        }
    }

    private void finishTaskAndNotify() {
        Runnable callback = taskHolder != null ? taskHolder.getTask() : null;
        this.stopTask();
        if (callback != null) {
            callback.run();
        }
    }

    private void transitionPhase(TravelOption next) {
        if (currentTravelOption != next) {
            NebulaChatLogger.logText("Beacon Solver", currentTravelOption + " -> " + next);
        }
        currentTravelOption = next;
        context.reset();
    }

    private boolean getEnabled() { return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]); }
    private MinMaxValue getClickDelay() { return (MinMaxValue) clickDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]); }
    private long getTimestamp() { return BeaconTunerSolver.INSTANCE.computeTimestamp(this.getClickDelay()); }

    public static final boolean isInactive() { return !INSTANCE.getEnabled(); }
    public static final long computeTimestamp(BeaconSolverFeature solver) { return solver.getTimestamp(); }
    public static final void processBeaconSolverFeature(BeaconSolverFeature solver, boolean closedInTime) { solver.enterCheckPhase(closedInTime); }

    public static final Unit onLabel(String title) {
        BeaconMenuOpener.INSTANCE.applyLabel(title, () -> computeTimestamp(INSTANCE));
        return Unit.INSTANCE;
    }

    public static final Unit onLabelSecondary(String title) {
        if (INSTANCE.isRunning() && currentTravelOption == TravelOption.TUNING) {
            INSTANCE.openTuneFrequencyMenu();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onBlockPos(BlockPos pos, String err) {
        if (!INSTANCE.isRunning() || currentTravelOption != TravelOption.OPENING) {
            return Unit.INSTANCE;
        }
        if (enabled) {
            INSTANCE.failBeaconVisit("Couldn't open Tune Frequency (" + err + ")");
        } else {
            NebulaChatLogger.logText("Beacon Solver", "Couldn't open Tune Frequency (" + err + "), walking closer");
            INSTANCE.walkCloserToBeacon(pos);
        }
        return Unit.INSTANCE;
    }

    public static final Unit onLabelPrimary(String err) {
        if (INSTANCE.isRunning() && currentTravelOption == TravelOption.RETURN) {
            NebulaChatLogger.processTextPrimary("Beacon Solver", "Couldn't get back to where the macro was (" + err + ")");
            INSTANCE.finishTaskAndNotify();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onLabelFallback(String err) {
        if (INSTANCE.isRunning() && currentTravelOption == TravelOption.TRAVEL) {
            INSTANCE.failBeaconVisit("Couldn't get to the " + currentSkyblockBeaconLocation.getLabel() + " (" + err + ")");
        }
        return Unit.INSTANCE;
    }

    public static final Unit onLabelExtra(String err) {
        if (INSTANCE.isRunning() && currentTravelOption == TravelOption.CLOSER) {
            NebulaChatLogger.logText("Beacon Solver", "Couldn't walk closer to the " + currentSkyblockBeaconLocation.getLabel() + " (" + err + ")");
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            INSTANCE.openTuneFrequencyMenu();
        }
        return Unit.INSTANCE;
    }

    public static final void updateStateAlt() {
        if (INSTANCE.isRunning() && currentTravelOption == TravelOption.TRAVEL) {
            INSTANCE.verifyBeaconInRange();
        }
    }

    public static final void updateStateAux() {
        if (INSTANCE.isRunning() && currentTravelOption == TravelOption.CLOSER) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            INSTANCE.openTuneFrequencyMenu();
        }
    }

    public static final void updateStateCurrent() {
        if (INSTANCE.isRunning() && currentTravelOption == TravelOption.RETURN) {
            INSTANCE.finishTaskAndNotify();
        }
    }

    public static final void updateStateFallback() {
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, (Function0) BeaconSolverFeature::runCallback);
    }

    public static final Unit runCallback() {
        if (MacroLifecycleManager.INSTANCE.getActiveMacro() == ForagingMacroFeature.INSTANCE) {
            ForagingMacroFeature.INSTANCE.unpause(MacroInterruptType.BEACON);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveBeaconSolver(boolean closedInTime) {
        NebulaChatLogger.logText("Beacon Solver", "Tune Frequency closed" + (closedInTime ? " with the signal in time" : ""));
        return Unit.INSTANCE;
    }

    public static final class TaskHolder {
        public final Runnable task;
        public static final int COUNT = 8;

        public TaskHolder(Runnable task) {
            this.task = task;
        }

        public final Runnable getTask() {
            return this.task;
        }
    }

    public enum TravelOption {
        TRAVEL,
        OPENING,
        CLOSER,
        TUNING,
        CHECK,
        RETURN;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
