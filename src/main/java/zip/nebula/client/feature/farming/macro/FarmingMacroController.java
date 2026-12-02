package zip.nebula.client.feature.farming.macro;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Stream;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.InputInterceptor;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.feature.farming.FarmRouteValidator;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.feature.farming.PestMacroFeature;
import zip.nebula.client.feature.farming.VisitorsMacroFeature;
import zip.nebula.client.feature.farming.pest.AutoPestRepellentFeature;
import zip.nebula.client.feature.farming.pest.AutoPestTrapsFeature;
import zip.nebula.client.feature.farming.pest.AutoSprayonatorFeature;
import zip.nebula.client.feature.farming.pest.LassoPestsFeature;
import zip.nebula.client.feature.farming.pest.PestExchangeTask;
import zip.nebula.client.feature.farming.pest.PestSwapSettings;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.feature.farming.route.FarmEditorFeature;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingPosition;
import zip.nebula.client.feature.farming.route.FarmingRouteLane;
import zip.nebula.client.feature.farming.route.FarmingRouteSnapshot;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MouseUngrabController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class FarmingMacroController {
    private FarmingMacroController() {
    }

    public static boolean isBusy(FarmingMacroFeature self) {
        if (SkyBlockProfileTracker.INSTANCE.isProfileReady()) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "You can't farm in someone else's Garden!");
            return false;
        }
        if (!FarmingRouteStore.INSTANCE.isReady()
            && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Your farms haven't loaded yet, try again in a moment.");
            return false;
        }
        if (FarmingRouteStore.INSTANCE.isReady() && !hasAnyValidSetup()) {
            FarmEditorFeature.INSTANCE.applyLabelSecondary("You don't have a finished farm yet!");
            return false;
        }
        return true;
    }

    private static boolean hasAnyValidSetup() {
        for (Object item : FarmingRouteStore.INSTANCE.getItems()) {
            if (FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot((FarmSetup) item).isState()) {
                return true;
            }
        }
        return false;
    }

    public static boolean onEnable(FarmingMacroFeature self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }

        Vec3 playerPos = player.position();
        FarmSetup selectedSetup = selectStartupFarm(self, playerPos);
        if (selectedSetup == null) {
            reportMissingFarm();
            return false;
        }

        FarmingRouteStore.INSTANCE.resolvePayloadForLabel(selectedSetup.getName());
        FarmingRouteSnapshot snapshot = FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(selectedSetup);
        SkyblockCropType cropType = selectedSetup.getFarmType();
        if (cropType == null) {
            return self.canHandleLabel("Farm '" + selectedSetup.getName() + "' has no crop selected!");
        }

        String blocker = findStartupBlocker(self);
        if (blocker != null) {
            return self.canHandleLabel(blocker);
        }

        boolean inHotbar = FarmingToolCatalog.INSTANCE.canHandleWheat(cropType);
        if (!inHotbar && !FarmingToolCatalog.INSTANCE.canHandleWheatSecondary(cropType)) {
            return self.canHandleLabel("You don't have a " + cropType.getLabel() + " farming tool in your inventory!");
        }

        FarmingRouteLane startLane = FarmRouteValidator.INSTANCE.computeFarmingRouteLane(snapshot, playerPos);
        FarmingMacroFeature.farmingRouteSnapshot = snapshot;
        FarmingMacroFeature.tickCounter = 0;
        FarmingMacroFeature.count = player.getInventory().getSelectedSlot();
        SqueakyMousematController.INSTANCE.resetState();
        NebulaChatLogger.processText(self.getMacroName(), "Farming " + selectedSetup.getName() + " (" + cropType.getLabel() + ")");
        warnNearbyWoodenTrapdoors(self, playerPos);
        acquireInitialRouteState(self, snapshot, startLane, playerPos);

        if (!inHotbar) {
            self.applySkyblockCropType(cropType);
        }
        return true;
    }

    private static FarmSetup selectStartupFarm(FarmingMacroFeature self, Vec3 playerPos) {
        FarmSetup editorSetup = FarmEditorFeature.INSTANCE.getFarmSetup();
        if (editorSetup != null
            && FarmEditorFeature.INSTANCE.isUiState()
            && FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(editorSetup).isState()) {
            return editorSetup;
        }

        FarmSetup nearSetup = FarmingRouteStore.INSTANCE.resolveFarmSetupForVec(playerPos);
        if (nearSetup != null) {
            return nearSetup;
        }

        FarmSetup plotSetup = self.resolveFarmSetupForVec(playerPos);
        if (plotSetup != null) {
            return plotSetup;
        }

        FarmingPosition gardenSpawn = FarmingRouteStore.INSTANCE.getFarmingPosition();
        if (gardenSpawn == null) {
            return null;
        }
        return FarmingRouteStore.INSTANCE.resolveFarmSetupForVec(WorldUtils.topCenterOf(gardenSpawn.getBlockPos()));
    }

    private static void reportMissingFarm() {
        StringBuilder names = new StringBuilder();
        boolean first = true;
        for (Object item : FarmingRouteStore.INSTANCE.getItems()) {
            if (!first) {
                names.append(", ");
            }
            names.append(((FarmSetup) item).getName());
            first = false;
        }
        FarmEditorFeature.INSTANCE.applyLabelSecondary(
            "Stand on or near one of your farms, or start on a farm once so the macro can move your Garden spawn there. Farms: "
                + names
                + "."
        );
    }

    private static String findStartupBlocker(FarmingMacroFeature self) {
        String[] baseChecks = new String[]{
            PestSwapSettings.INSTANCE.getLabel(),
            JacobSContestFeature.INSTANCE.getLabel(),
            PestExchangeTask.INSTANCE.getLabel(),
            AutoSprayonatorFeature.INSTANCE.getLabel(),
            AutoPestRepellentFeature.INSTANCE.getLabelPrimary()
        };
        for (String check : baseChecks) {
            if (check != null) {
                return check;
            }
        }

        if (self.getHandlePests()) {
            String pestBlocker = firstNonNull(
                AutoPestTrapsFeature.INSTANCE.getLabel(),
                LassoPestsFeature.INSTANCE.getText(),
                PestMacroFeature.INSTANCE.getTravelConfig().getText()
            );
            if (pestBlocker != null) {
                return pestBlocker;
            }
        }

        if (self.getHandleVisitors()) {
            return VisitorsMacroFeature.INSTANCE.getTravelConfig().getText();
        }
        return null;
    }

    private static String firstNonNull(String first, String second, String third) {
        if (first != null) {
            return first;
        }
        return second != null ? second : third;
    }

    private static void warnNearbyWoodenTrapdoors(FarmingMacroFeature self, Vec3 playerPos) {
        BlockPos center = WorldUtils.toBlockPos(playerPos);
        Iterator<?> posIt = BlockQueryUtil.boxPositions(center.offset(-5, -1, -5), center.offset(5, 4, 5)).iterator();
        while (posIt.hasNext()) {
            BlockPos pos = (BlockPos) posIt.next();
            if (WorldUtils.getBlockStateOrCached(pos).is(BlockTags.WOODEN_TRAPDOORS)) {
                NebulaChatLogger.processTextPrimary(
                    self.getMacroName(),
                    "Wooden trapdoors near you may prevent etherwarping out of the farm. Please replace them with iron trapdoors."
                );
                return;
            }
        }
    }

    private static void acquireInitialRouteState(
        FarmingMacroFeature self,
        FarmingRouteSnapshot snapshot,
        FarmingRouteLane startLane,
        Vec3 playerPos
    ) {
        if (startLane != null) {
            FarmingMacroFeature.farmingRouteLane = startLane;
            NebulaChatLogger.logText(
                self.getMacroName(),
                "Start acquired "
                    + self.computeLabelPrimary(startLane)
                    + " laneDistance="
                    + NebulaRuntime.formatText(startLane.resolveDistanceForVecSecondary(playerPos))
                    + " pos="
                    + NebulaRuntime.resolveTextEntry(playerPos)
            );
            self.applyNoneOption(FarmingMacroFeature.NoneOption.ROTATE);
            FarmingMacroFeature.contextFallback.reset();
            return;
        }

        if (FarmRouteValidator.matchesFarmRouteValidator(FarmRouteValidator.INSTANCE, snapshot, playerPos, 0.0, 4, null)) {
            self.applyVec(self.computeVecPrimary(snapshot), false);
            return;
        }
        if (FarmRouteValidator.INSTANCE.canHandleFarmingRouteSnapshot(snapshot, playerPos, 10.0)) {
            self.applyVec(self.computeVec(snapshot), true);
            return;
        }
        self.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
    }

    public static void onFullPause(FarmingMacroFeature self) {
        boolean wasSwapping = self.isReadyAux();
        for (Object obj : FarmingMacroFeature.itemsSecondary) {
            ((SubTaskBase) obj).stopIfRunning();
        }
        PestSwapSettings.INSTANCE.updateState();
        self.updateStateAux();
        if (self.getNoneOption() == FarmingMacroFeature.NoneOption.RETURNING) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        FarmingMacroFeature.processFarmingMacroFeature(self, true, true, false, 4, null);
        self.applyNoneOption(wasSwapping ? FarmingMacroFeature.NoneOption.REWARP : FarmingMacroFeature.NoneOption.FIND_LANE);
        FarmingMacroFeature.farmingRouteLane = null;
    }

    public static void onWorldChange(FarmingMacroFeature self) {
        FarmingMacroFeature.processFarmingMacroFeature(self, true, true, false, 4, null);
        FarmingMacroFeature.enabled = false;
        if (self.getNoneOption() != FarmingMacroFeature.NoneOption.WAIT_REWARP) {
            boolean wasSwapping = self.isReadyAux();
            PestSwapSettings.INSTANCE.updateState();
            self.updateStateAux();
            FarmingMacroFeature.farmingRouteLane = null;
            self.applyNoneOption(wasSwapping ? FarmingMacroFeature.NoneOption.REWARP : FarmingMacroFeature.NoneOption.FIND_LANE);
        }
    }

    public static void onKeybindPre(FarmingMacroFeature self) {
        if (!self.isReadyPending()
            || MinecraftAccessor.getInstance().gui.screen() != null
            || !MinecraftAccessor.getInstance().options.keyAttack.isDown()
            || InputController.INSTANCE.getClickCount(MinecraftAccessor.getInstance().options.keyAttack) > 0) {
            return;
        }
        if (!MinecraftAccessor.getInstance().mouseHandler.isMouseGrabbed()
            && !MouseUngrabController.INSTANCE.isMouseUngrabbed()
            && !InputInterceptor.INSTANCE.isIntercepting()) {
            InputController.INSTANCE.leftClick();
        }
    }

    @SuppressWarnings("rawtypes")
    public static void executeNativeIndex(FarmingMacroFeature self, Integer intVal) {
        FarmSetup targetSetup = FarmingMacroFeature.farmSetup;
        if (targetSetup == null) {
            return;
        }
        FarmingPosition spawnPos = targetSetup.getFarmingPosition();
        if (spawnPos == null) {
            return;
        }
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            (Runnable) () -> onFarmSwitchArrived(targetSetup),
            (Function1) str -> FarmingMacroFeature.onIndex(intVal, targetSetup, (String) str)
        );
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(spawnPos.getBlockPos()),
            self.getTravelConfig(),
            settings,
            null,
            8,
            null
        );
    }

    @SuppressWarnings("rawtypes")
    private static void onFarmSwitchArrived(FarmSetup setup) {
        FarmingMacroFeature instance = FarmingMacroFeature.INSTANCE;
        if (instance.getNoneOption() == FarmingMacroFeature.NoneOption.SWITCHING_FARM
            && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), instance)) {
            PestSwapSettings.INSTANCE.applyFunctionPrimary(
                (Function0) () -> {
                    instance.applyFarmSetup(setup);
                    return Unit.INSTANCE;
                },
                (Function1) msg -> {
                    instance.applyLabelPrimary((String) msg);
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @SuppressWarnings("rawtypes")
    public static void swapSetupForPests(FarmingMacroFeature self, PestVacuumController.Settings settings) {
        self.applyNoneOption(FarmingMacroFeature.NoneOption.SWAPPING_SETUP);
        PestSwapSettings.INSTANCE.applyFunction(
            (Function0) () -> {
                AutoPestTrapsFeature.INSTANCE.applyUnit(
                    Unit.INSTANCE,
                    (Function0) () -> {
                        PestVacuumController.INSTANCE.processUnit(Unit.INSTANCE, settings);
                        return Unit.INSTANCE;
                    }
                );
                return Unit.INSTANCE;
            },
            (Function1) msg -> {
                self.applyLabelPrimary((String) msg);
                return Unit.INSTANCE;
            }
        );
    }

    @SuppressWarnings("rawtypes")
    public static void runAfterPestExchange(Function0 action) {
        if (PestExchangeTask.INSTANCE.isReadyPrimary()) {
            PestExchangeTask.INSTANCE.applyUnit(Unit.INSTANCE, action);
        } else {
            action.invoke();
        }
    }

    public static void completeRewarp(FarmingMacroFeature self) {
        FarmingMacroFeature.farmingRouteLane = null;
        long coercedDelay = KotlinStdlib.durationUnbox(
            (Duration) RangesKt.coerceAtLeast(
                KotlinStdlib.durationBox(self.getTimestamp()),
                KotlinStdlib.durationBox(DurationKt.toDuration(500, DurationUnit.MILLISECONDS))
            )
        );
        self.applyTimestamp(coercedDelay);
        NebulaChatLogger.logText(
            self.getMacroName(),
            "Rewarp completed at pos=" + NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position()) + ", reacquiring after delay"
        );
        self.applyNoneOption(FarmingMacroFeature.NoneOption.FIND_LANE);
    }

    public static void handleTeleportingTo(FarmingMacroFeature self, int idx) {
        String destination = idx == 0 ? "the Barn" : "Plot " + idx;
        String setupName = FarmingMacroFeature.farmSetup != null ? FarmingMacroFeature.farmSetup.getName() : null;
        NebulaChatLogger.logText(self.getMacroName(), "Teleporting to " + destination + " for '" + setupName + "'");
        FarmingMacroFeature.index = idx;
        FarmingMacroFeature.contextPending.reset();
        String commandTarget = idx == 0 ? "barn" : String.valueOf(idx);
        NebulaChatLogger.valueWithDefaults("/tptoplot " + commandTarget, false, 2, null);
    }

    public static void blacklistPlotIfUnknown(FarmingMacroFeature self, int idx) {
        int slotIdx = PestVacuumController.INSTANCE.getItems().indexOf(idx);
        if (slotIdx >= 0 && self.resolveUnknownOptionForCount(idx) == FarmingMacroFeature.UnknownOption.UNKNOWN) {
            int[] current = self.getCountArray();
            int[] copy = Arrays.copyOf(current, current.length);
            copy[slotIdx] = FarmingMacroFeature.UnknownOption.BLACKLISTED.ordinal();
            FarmingMacroFeature.contextPrimary.setValue(copy);
        }
    }

    public static Unit onToolPrepared(SkyblockCropType cropType, boolean moved) {
        FarmingMacroFeature instance = FarmingMacroFeature.INSTANCE;
        if (instance.getNoneOption() != FarmingMacroFeature.NoneOption.PREPARING_TOOL
            || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), instance)) {
            return Unit.INSTANCE;
        }
        if (!moved) {
            instance.applyLabelPrimary("Couldn't move your " + cropType.getLabel() + " tool into the hotbar.");
            return Unit.INSTANCE;
        }
        NebulaChatLogger.logText(instance.getMacroName(), "Moved " + cropType.getLabel() + " tool into the hotbar");
        FarmingMacroFeature.farmingRouteLane = null;
        instance.applyNoneOption(FarmingMacroFeature.NoneOption.FIND_LANE);
        return Unit.INSTANCE;
    }

    public static void handleRewarpStep(FarmingMacroFeature self) {
        FarmSetup currentSetup = FarmingMacroFeature.farmingRouteSnapshot != null
            ? FarmingMacroFeature.farmingRouteSnapshot.getSetup()
            : null;
        FarmingPosition setupSpawn = currentSetup != null ? currentSetup.getFarmingPosition() : null;
        FarmingPosition gardenSpawn = FarmingRouteStore.INSTANCE.getFarmingPosition();
        boolean spawnDiffers = setupSpawn != null && gardenSpawn != null && !Objects.equals(gardenSpawn, setupSpawn);
        FarmingMacroFeature.processFarmingMacroFeature(self, false, true, false, 4, null);

        boolean spawnOffRoute = spawnDiffers && !FarmRouteValidator.matchesFarmRouteValidator(
            FarmRouteValidator.INSTANCE,
            FarmingMacroFeature.farmingRouteSnapshot,
            WorldUtils.topCenterOf(gardenSpawn.getBlockPos()),
            0.0,
            4,
            null
        );
        if (spawnDiffers
            && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN
            && (spawnOffRoute || FarmingRouteStore.INSTANCE.isReadyPrimary())) {
            String locationKind = spawnOffRoute ? "off the farm" : "mid-farm";
            NebulaChatLogger.logText(
                self.getMacroName(),
                "Garden spawn is " + locationKind + ", flying to the start of '" + currentSetup.getName() + "'"
            );
            FarmingMacroFeature.farmSetup = currentSetup;
            self.runNativeAction();
            return;
        }

        if (self.getNoneOption() != FarmingMacroFeature.NoneOption.REWARP) {
            self.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
        }
        if (CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextNext, false, 1, null)) {
            FarmingMacroFeature.rewarps.applyDistance(1.0);
            FarmingMacroFeature.vec = MinecraftAccessor.getPlayer().position();
            NebulaChatLogger.valueWithDefaults("/warp garden", false, 2, null);
            BlocksPerSecondTracker.INSTANCE.updateState();
            FarmingMacroFeature.contextAlt.reset();
            self.applyNoneOption(FarmingMacroFeature.NoneOption.WAIT_REWARP);
        }
    }

    public static void handlePendingPlotTeleport(FarmingMacroFeature self) {
        Integer pendingPlot = FarmingMacroFeature.index;
        if (pendingPlot == null) {
            return;
        }
        int targetPlot = pendingPlot;
        ChunkPos playerChunk = MinecraftAccessor.getPlayer().chunkPosition();
        boolean chunksLoaded = areNearbyChunksLoaded(playerChunk);
        boolean arrived = PestVacuumController.INSTANCE.computeCount(MinecraftAccessor.getPlayer().position()) == targetPlot
            && chunksLoaded;
        if (arrived || CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextPending, false, 1, null)) {
            FarmingMacroFeature.index = null;
            self.executeNativeIndex(targetPlot == 0 ? pendingPlot : null);
        }
    }

    private static boolean areNearbyChunksLoaded(ChunkPos center) {
        ClientLevel level = MinecraftAccessor.getLevel();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (!level.getChunkSource().hasChunk(center.x() + dx, center.z() + dz)) {
                    return false;
                }
            }
        }
        return true;
    }

    @SuppressWarnings("rawtypes")
    public static void travelToRoute(FarmingMacroFeature self, Vec3 targetVec, boolean far) {
        NebulaChatLogger.logText(
            self.getMacroName(),
            "Travelling to the route at "
                + NebulaRuntime.resolveTextEntry(targetVec)
                + " far="
                + far
                + " pos="
                + NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position())
        );
        self.applyNoneOption(FarmingMacroFeature.NoneOption.RETURNING);
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            FarmingMacroController::onReturnArrived,
            (Function1) str -> onReturnFailed()
        );
        if (far) {
            PathfindingEngine.handlePathfindingEngineExtra(
                PathfindingEngine.INSTANCE,
                SpatialTargetFactory.fromVec3(targetVec),
                self.getTravelConfig(),
                settings,
                null,
                8,
                null
            );
        } else {
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE,
                SpatialTargetFactory.fromVec3(targetVec),
                null,
                settings,
                null,
                10,
                null
            );
        }
    }

    private static void onReturnArrived() {
        FarmingMacroFeature instance = FarmingMacroFeature.INSTANCE;
        if (instance.getNoneOption() == FarmingMacroFeature.NoneOption.RETURNING) {
            FarmingMacroFeature.farmingRouteLane = null;
            instance.applyNoneOption(FarmingMacroFeature.NoneOption.FIND_LANE);
        }
    }

    private static Unit onReturnFailed() {
        FarmingMacroFeature instance = FarmingMacroFeature.INSTANCE;
        if (instance.getNoneOption() == FarmingMacroFeature.NoneOption.RETURNING) {
            NebulaChatLogger.processTextPrimary(instance.getMacroName(), "Couldn't get back to the farm, warping");
            instance.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
        }
        return Unit.INSTANCE;
    }

    @SuppressWarnings("rawtypes")
    public static void switchFarmForContest(
        FarmingMacroFeature self,
        JacobSContestFeature.FarmSwitch farmSwitch,
        String reason
    ) {
        FarmingMacroFeature.processFarmingMacroFeature(self, false, true, false, 4, null);
        String targetName = farmSwitch.getSetup().getName();
        FarmSetup activeSetup = FarmingMacroFeature.farmingRouteSnapshot != null
            ? FarmingMacroFeature.farmingRouteSnapshot.getSetup()
            : null;
        String activeName = activeSetup != null ? activeSetup.getName() : null;

        if (Objects.equals(targetName, activeName)) {
            self.applyContext(
                new PestVacuumController.Settings(
                    self.resolveTaskForFunction((Function0) FarmingMacroFeature::runCallback)
                )
            );
            return;
        }

        NebulaChatLogger.processText(self.getMacroName(), "Switching to '" + targetName + "' " + reason);
        FarmingMacroFeature.farmSetup = farmSwitch.getSetup();
        if (farmSwitch.isCleanPests()) {
            self.applyContext(
                new PestVacuumController.Settings(
                    self.resolveTaskForFunction((Function0) () -> {
                        FarmingMacroFeature.INSTANCE.runNativeAction();
                        return Unit.INSTANCE;
                    })
                )
            );
        } else {
            self.runNativeAction();
        }
    }

    public static void syncGardenSpawnOrAdvance(FarmingMacroFeature self) {
        if (FarmingRouteStore.INSTANCE.isReadyFallback()) {
            self.updateStateActive();
            return;
        }
        BlockPos playerBlock = MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer());
        if (!FarmingRouteStore.INSTANCE.isReadyPrimary()
            && !Objects.equals(FarmingRouteStore.INSTANCE.getFarmingPosition(), FarmRouteUtils.toRoutePos(playerBlock))) {
            NebulaChatLogger.logText(self.getMacroName(), "Moving the Garden spawn to " + playerBlock + " to resume here later");
            NebulaChatLogger.valueWithDefaults("/setspawn", false, 2, null);
        }
    }

    public static void startFarmSwitchTravel(FarmingMacroFeature self) {
        FarmSetup targetSetup = FarmingMacroFeature.farmSetup;
        if (targetSetup == null) {
            return;
        }
        FarmingPosition spawnPos = targetSetup.getFarmingPosition();
        if (spawnPos == null) {
            return;
        }
        self.applyNoneOption(FarmingMacroFeature.NoneOption.SWITCHING_FARM);
        int targetPlot = PestVacuumController.INSTANCE.computeCount(WorldUtils.topCenterOf(spawnPos.getBlockPos()));
        if (targetPlot > 0 && !self.canHandleCount(targetPlot)) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            int currentPlot = player != null ? PestVacuumController.INSTANCE.computeCount(player.position()) : 0;
            if (currentPlot != targetPlot) {
                self.handleTeleportingTo(targetPlot);
                return;
            }
        }
        FarmingMacroFeature.processFarmingMacroFeature(self, null, 1, null);
    }

    public static boolean isPlayerInCobweb() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        if (player == null || level == null) {
            return false;
        }
        Stream<BlockState> blockStates = level.getBlockStates(player.getBoundingBox());
        return blockStates != null && blockStates.anyMatch(state -> state.is(Blocks.COBWEB));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void checkDirtBlockFailsafe(
        FarmingMacroFeature.DirtBlockFailsafe detector,
        HashSet seenSet
    ) {
        if (!FarmingMacroFeature.INSTANCE.isReadyPending()) {
            return;
        }
        AABB bounds = MinecraftAccessor.getPlayer().getBoundingBox().inflate(0.1, 0.0, 0.1);
        BlockPos minPos = BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ);
        BlockPos maxPos = BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ);
        for (BlockPos pos : BlockPos.betweenClosed(minPos, maxPos)) {
            if (!seenSet.contains(pos) && WorldUtils.getBlockStateOrCached(pos).is(Blocks.DIRT) && isDirtOnRouteLane(pos)) {
                BlockPos immutablePos = pos.immutable();
                seenSet.add(immutablePos);
                detector.triggerFailsafe(MapsKt.mapOf(TuplesKt.to("dirt", immutablePos.toShortString())));
                return;
            }
        }
    }

    private static boolean isDirtOnRouteLane(BlockPos pos) {
        for (Object item : FarmingMacroFeature.INSTANCE.getItems()) {
            FarmingRouteLane lane = (FarmingRouteLane) item;
            if (lane.getLaneBlocks().contains(pos.below()) || lane.getLaneBlocks().contains(pos.below(2))) {
                return true;
            }
        }
        return false;
    }
}
