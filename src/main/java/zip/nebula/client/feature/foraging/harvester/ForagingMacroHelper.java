package zip.nebula.client.feature.foraging.harvester;

import java.util.Collection;
import java.util.Locale;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.feature.foraging.AbstractTreeChopper;
import zip.nebula.client.feature.foraging.BeaconSolverFeature;
import zip.nebula.client.feature.foraging.ForagingAxeManager;
import zip.nebula.client.feature.foraging.ForagingBlock;
import zip.nebula.client.feature.foraging.ForagingMacroFeature;
import zip.nebula.client.feature.foraging.ForagingStatsFetcher;
import zip.nebula.client.feature.foraging.ForagingTreeRegistry;
import zip.nebula.client.feature.foraging.ForagingTreeScanner;
import zip.nebula.client.feature.foraging.ForagingTreeStrategy;
import zip.nebula.client.feature.foraging.hud.ForagingEventSupport;
import zip.nebula.client.feature.foraging.hud.ForagingTargetScorer;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.engine.ForagingRoute;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class ForagingMacroHelper {
    private ForagingMacroHelper() {
    }

    public static void tickStartupScan(ForagingMacroFeature self) {
        if (!SkyBlockProfileTracker.INSTANCE.isAltActive()) {
            return;
        }
        if (self.isReadyActive() && ForagingTreeScanner.INSTANCE.getItems().isEmpty()) {
            ForagingTreeScanner.INSTANCE.scanTreesWithFilter(
                self.getForagingBlock(),
                (Function1) str -> ForagingMacroFeature.onLabel((String) str)
            );
            return;
        }
        ForagingMacroFeature.enabledPrimary = false;
        ForagingMacroFeature.currentPhase = ForagingMacroFeature.Phase.FETCHING_SWEEP;
        ForagingStatsFetcher.INSTANCE.applyTask(ForagingMacroFeature::updateStateFallback);
    }

    public static void tickActiveForaging(ForagingMacroFeature self) {
        if (PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
            PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
            return;
        }
        if (JerryHandlerFeature.INSTANCE.shouldJerryHandlerNow()) {
            JerryHandlerFeature.INSTANCE.updateJerryHandlerNow();
            return;
        }
        ForagingTreeStrategy strategy = ForagingMacroFeature.foragingTreeStrategy;
        if (self.isReadyCached()) {
            AbstractTreeChopper chopper = strategy instanceof AbstractTreeChopper c ? c : null;
            if (!ForagingMacroFeature.enabled && chopper != null && chopper.getActiveTreeTarget() != null) {
                chopper.tickTreeMovement();
            } else {
                executeRouteStep(self);
            }
        } else if (strategy != null) {
            strategy.tickTreeMovement();
        }
    }

    public static boolean checkIslandAndAreaReady(ForagingMacroFeature self, SkyBlockProfileTracker.Stage stage) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null && player.isPassenger()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            return false;
        }
        boolean readyOnIsland = SkyBlockProfileTracker.INSTANCE.getEntry() != stage
            || (SkyBlockProfileTracker.INSTANCE.isAltActive()
                && SkyBlockProfileTracker.INSTANCE.isFallbackActive()
                && PathfindingMapCache.INSTANCE.isActive());
        if (!readyOnIsland) {
            return false;
        }
        if ((Boolean) self.getOverlayHud().getPredicate().invoke()) {
            if (ForagingMacroFeature.currentPhase == ForagingMacroFeature.Phase.IDLE) {
                ForagingMacroFeature.currentPhase = ForagingMacroFeature.Phase.FORAGING;
            }
            return true;
        }
        return false;
    }

    public static boolean handleEnable(
        ForagingMacroFeature self,
        NamedSettingOption configuredRoute,
        Function0<ForagingTreeStrategy> strategyFactory,
        Runnable disableTopBranchEtherwarp
    ) {
        RouteBase selectedRoute = resolveConfiguredRouteForStart(self, configuredRoute);
        if (self.isReadyCached() && selectedRoute == null) {
            return false;
        }
        if (ForagingAxeManager.INSTANCE.getIndex() == null) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unable to find any axe in the hotbar!");
            return false;
        }
        if (!validateTeleportItemIfNeeded(self, disableTopBranchEtherwarp)) {
            return false;
        }
        ForagingMacroFeature.context = ForagingTargetScorer.createBlockSelector(self, self.isReadyActive());
        ForagingMacroFeature.foragingTreeStrategy = strategyFactory.invoke();
        if (selectedRoute != null) {
            ForagingMacroFeature.contextPrimary = selectedRoute;
            ForagingMacroFeature.contextSecondary = RouteRenderingFeature.INSTANCE.getRouteData();
            RouteRenderingFeature.INSTANCE.setRouteData(selectedRoute);
        }
        ForagingAxeManager.INSTANCE.hasState();
        ForagingMacroFeature.currentPhase = ForagingMacroFeature.Phase.FETCHING_SWEEP;
        ForagingMacroFeature.enabledPrimary = true;
        if (self.isReadyActive()) {
            ForagingTreeScanner.INSTANCE.scanTreesForBlockType(self.getForagingBlock());
        }
        return true;
    }

    private static RouteBase resolveConfiguredRouteForStart(
        ForagingMacroFeature self,
        NamedSettingOption configured
    ) {
        if (!self.isReadyCached()) {
            return null;
        }
        if (configured == null) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "No route configured!");
            return null;
        }
        if (configured instanceof RouteBase routeBase) {
            return routeBase;
        }
        if (configured instanceof MultiRoute multiRoute) {
            RouteBase picked = (RouteBase) CollectionsKt.randomOrNull(multiRoute.getRoutes(), Random.Default);
            if (picked == null) {
                NebulaChatLogger.processTextSecondary(
                    self.getMacroName(),
                    "The configured route does not contain any routes!"
                );
            }
            return picked;
        }
        throw new NoWhenBranchMatchedException();
    }

    private static boolean validateTeleportItemIfNeeded(
        ForagingMacroFeature self,
        Runnable disableTopBranchEtherwarp
    ) {
        if (!self.isReadyActive() || !self.isReady()) {
            return true;
        }
        String[] teleportIds = new String[] { "ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END" };
        if (SkyBlockMenuHelper.INSTANCE.resolveCount(teleportIds) != null) {
            return true;
        }
        int selector = self.getTreeSelectorIndex();
        if (selector == 7) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unable to find AOTV/AOTE in the hotbar!");
            return false;
        }
        if (selector == 8) {
            NebulaChatLogger.processTextSecondary(
                self.getMacroName(),
                "Helix foraging requires an AOTV/AOTE with Etherwarp in the hotbar!"
            );
            return false;
        }
        NebulaChatLogger.processTextSecondary(
            self.getMacroName(),
            "Unable to find AOTV/AOTE in the hotbar! Disabling Etherwarp to Top Branches feature..."
        );
        disableTopBranchEtherwarp.run();
        return true;
    }

    public static void executeRouteStep(ForagingMacroFeature self) {
        ForagingMacroFeature.enabled = true;
        if (!RouteExecutor.INSTANCE.isRunning() && !MinecraftAccessor.getPlayer().onGround()) {
            return;
        }
        if (ForagingMacroFeature.contextPrimary == null) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "No route configured!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        WalkSettings walkSettings = new WalkSettings(
            new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false, 127, null),
            false, null, false, false, false, null, null, false, 0.0, null, 2046, null
        );
        PathfindingEngine.Settings pathSettings = new PathfindingEngine.Settings(
            null, null, null, 0.0, null, null, 0.0, false, 0L, walkSettings,
            null, null, null, null, null, null, false, 130559, null
        );
        EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings = new EtherwarpExecutorTask.EtherwarpSettings(
            new RotationSettings(
                self.getEtherwarpRotationDurationMultiplier().doubleValue(),
                false, false, null, null, null, null, 126, null
            ),
            false, false, false, false, null, false, null, null, null, null, null, null, null, null, 32766, null
        );
        RouteExecutor.INSTANCE.processTargetPrimary(
            ForagingMacroFeature.contextPrimary,
            new RouteExecutor.RouteExecutorSettings(
                true, true, true, true, true, pathSettings, etherwarpSettings,
                ForagingMacroFeature::updateStatePrimary, ForagingMacroFeature::updateStateSecondary
            )
        );
    }

    public static void onRouteWaypointReached(boolean skipUnlinkedWaypoints) {
        AbstractTreeChopper chopper = ForagingMacroFeature.foragingTreeStrategy instanceof AbstractTreeChopper c
            ? c
            : null;
        ForagingRoute foragingRoute = ForagingMacroFeature.contextPrimary instanceof ForagingRoute r ? r : null;
        int waypointIndex = RouteExecutor.INSTANCE.getPrimaryCount();
        boolean skipUnlinked = foragingRoute != null
            && skipUnlinkedWaypoints
            && !foragingRoute.canHandleCount(waypointIndex);
        if (!skipUnlinked && chopper != null && chopper.hasAlternativeTree()) {
            ForagingMacroFeature.enabled = false;
        }
        ForagingMacroFeature.ENABLED = false;
    }

    public static void failRouteExecution(ForagingMacroFeature self) {
        String msg = "Failed to execute route! Disabling the macro...";
        NebulaChatLogger.processTextSecondary(self.getMacroName(), msg);
        DesktopNotificationService.INSTANCE.processText(self.getMacroName(), msg);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
    }

    public static String formatStatusLabel() {
        String beaconStatus = BeaconSolverFeature.INSTANCE.resolveTuningThe();
        if (beaconStatus != null) {
            return beaconStatus;
        }
        String[] delimiters = new String[] { "_" };
        return KotlinStringUtils.joinToString(
            KotlinStdlib.splitStrings(
                ForagingMacroFeature.currentPhase.name().toLowerCase(Locale.ROOT),
                delimiters,
                false,
                0,
                6
            ),
            " ",
            (Function1) word -> ForagingMacroFeature.resolveTextForLabel((String) word)
        );
    }

    public static String resolveForest(int selector) {
        return switch (selector) {
            case 0 -> "Forest";
            case 1 -> "Birch Park";
            case 2 -> "Spruce Woods";
            case 3 -> "Dark Thicket";
            case 4 -> "Savanna Woodland";
            case 5 -> "Jungle Island";
            case 6, 7, 8 -> null;
            default -> throw new IllegalArgumentException("Invalid tree selector: " + selector);
        };
    }

    public static SkyBlockProfileTracker.Stage resolveTargetStage(int selector) {
        if (selector == 0) {
            return SkyBlockProfileTracker.Stage.HUB;
        }
        if (selector >= 1 && selector < 6) {
            return SkyBlockProfileTracker.Stage.THE_PARK;
        }
        if (selector >= 6 && selector < 8) {
            return SkyBlockProfileTracker.Stage.GALATEA;
        }
        if (selector == 8) {
            return SkyBlockProfileTracker.Stage.TORRHUS_CANYON;
        }
        throw new IllegalArgumentException("Invalid tree selector: " + selector);
    }

    public static ForagingBlock resolveForagingBlock(int selector) {
        return switch (selector) {
            case 0 -> ForagingTreeRegistry.HubTrees.INSTANCE.getOAK();
            case 1 -> ForagingTreeRegistry.ParkTrees.INSTANCE.getBIRCH();
            case 2 -> ForagingTreeRegistry.ParkTrees.INSTANCE.getSPRUCE();
            case 3 -> ForagingTreeRegistry.ParkTrees.INSTANCE.getDARK_OAK();
            case 4 -> ForagingTreeRegistry.ParkTrees.INSTANCE.getACACIA();
            case 5 -> ForagingTreeRegistry.ParkTrees.INSTANCE.getJUNGLE();
            case 6 -> ForagingTreeRegistry.GalateaTrees.INSTANCE.getFIG();
            case 7 -> ForagingTreeRegistry.GalateaTrees.INSTANCE.getMANGROVE();
            case 8 -> ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX();
            default -> throw new IllegalArgumentException("Invalid tree selector: " + selector);
        };
    }

    public static void startReturnNavigation(
        ForagingMacroFeature.FailedNavigateEntry entry,
        Function0 action,
        Function1 callback,
        Runnable clearListener
    ) {
        NamedSettingOption targetLocation = ForagingMacroFeature.INSTANCE.getTargetLocation();
        if (targetLocation == null) {
            clearListener.run();
            callback.invoke(ForagingMacroFeature.INSTANCE.getNoReturnReason());
            return;
        }
        boolean allowWarp = (ForagingMacroFeature.INSTANCE.getJungleWarpUnlocked()
            && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_PARK)
            || SkyBlockProfileTracker.INSTANCE.getEntry()
                != ForagingMacroFeature.computeConsumerCallback(ForagingMacroFeature.INSTANCE);
        RouteExecutor.INSTANCE.processTarget(
            targetLocation,
            new RouteExecutor.RouteExecutorSettings(
                false, false, true, false, allowWarp,
                () -> ForagingMacroFeature.FailedNavigateEntry.processFailedNavigateEntry(entry, action),
                () -> ForagingMacroFeature.FailedNavigateEntry.processFailedNavigateEntry(entry, callback, action)
            )
        );
    }

    public static void handleReturnRetry(
        ForagingMacroFeature.FailedNavigateEntry entry,
        Function1 callback,
        Function0 action,
        Runnable clearListener
    ) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null && !player.isPassenger() && player.onGround()) {
            clearListener.run();
            callback.invoke("Failed to navigate to area!");
            return;
        }
        TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(
            1,
            (Function0) () -> ForagingMacroFeature.FailedNavigateEntry.onFailedNavigateEntry(entry, action, callback)
        );
    }

    public static void handleDisable(ForagingMacroFeature self) {
        RouteRenderingFeature.INSTANCE.setRouteData(ForagingMacroFeature.contextSecondary);
        ForagingMacroFeature.contextSecondary = null;
        ForagingMacroFeature.contextPrimary = null;
        self.resetTransientState();
        ForagingMacroFeature.foragingTreeStrategy = null;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        ForagingTreeScanner.INSTANCE.invalidateTreeScanCache();
    }

    public static void resetTransientState() {
        ForagingMacroFeature.currentPhase = ForagingMacroFeature.Phase.IDLE;
        RouteExecutor.INSTANCE.processTarget();
        if (ForagingMacroFeature.foragingTreeStrategy != null) {
            ForagingMacroFeature.foragingTreeStrategy.stopTreeStrategy();
        }
        ForagingMacroFeature.cache.invalidateAll();
        ForagingMacroFeature.cachePrimary.invalidateAll();
        ForagingMacroFeature.cacheSecondary.invalidateAll();
        ForagingMacroFeature.enabled = false;
        ForagingMacroFeature.ENABLED = false;
    }

    public static void recordBrokenSweepCollection(Collection<?> collection) {
        for (Object item : collection) {
            ForagingMacroFeature.cacheSecondary.put((BlockPos) item, Unit.INSTANCE);
        }
        ForagingEventSupport.scheduleAlphaSweepAudit(
            CollectionsKt.toList(collection),
            ForagingMacroFeature.itemsPrimary,
            updated -> {
                ForagingMacroFeature.itemsPrimary = updated;
                return Unit.INSTANCE;
            }
        );
    }
}
