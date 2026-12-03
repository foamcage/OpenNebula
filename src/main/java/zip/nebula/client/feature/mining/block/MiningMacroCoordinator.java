package zip.nebula.client.feature.mining.block;

import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.mining.AutoDrillRefuelTask;
import zip.nebula.client.feature.mining.AutoHotmUpgrader;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.MithrilGourmandHandler;
import zip.nebula.client.feature.mining.commissions.GlaciteLanternPlacer;
import zip.nebula.client.feature.mining.core.AbstractHeldItemAction;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.core.PristineDropTracker;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHostBridgeFeature;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class MiningMacroCoordinator {

    private static final BlockPos DWARVEN_CAMP_SPAWN = new BlockPos(0, 127, 200);
    private static final String COLD_RESET_CHAT = "The warmth of the campfire reduced your \u2744 Cold to 0!";

    private MiningMacroCoordinator() {
    }

    public static void onReceiveChat(MiningMacroFeature owner, ChatEvent.Receive receive) {
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (!owner.getAutoRefuel()
                && !MineshaftHostBridgeFeature.INSTANCE.isEntry()
                && AutoDrillRefuelTask.INSTANCE.canHandleLabel(message)) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(owner, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        MiningMacroFeature.itBelongsToAnotherPlayer.applyText(message);
        if (MiningMacroFeature.ENABLED_FALLBACK && !MiningMacroFeature.ENABLED_EXTRA && Objects.equals(message, COLD_RESET_CHAT)) {
            MiningMacroFeature.ENABLED_EXTRA = true;
        }
    }

    public static String getNoShaftSupportReason(MiningMacroFeature owner) {
        if (!owner.getRouteMode() && !owner.getDynamicMode()) {
            return "it mines in place (no Route Mode, no Dynamically Scan Nearby Veins)";
        }
        RouteExecutor.INSTANCE.stopTask();
        RouteExecutor.INSTANCE.processTarget();
        MiningMacroFeature.ENABLED_PRIMARY = false;
        scheduleCampWarp(owner, false, false, () -> {
            owner.updateStateDerived();
            return Unit.INSTANCE;
        });
        return null;
    }

    public static String getMineshaftUnavailableReason() {
        if (MiningMacroFeature.contextExtra != SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
            return "not mining in the Dwarven Mines";
        }
        if (MiningMacroFeature.ENABLED_FALLBACK) {
            return "warping to the camp";
        }
        if (!MiningMacroFeature.ENABLED) {
            return "a service is running";
        }
        if (PickaxeAbilityManager.INSTANCE.isStateSecondary()) {
            return "using the pickaxe ability";
        }
        if (MithrilGourmandHandler.INSTANCE.isRunning()) {
            return "Auto Gourmand";
        }
        if (AutoHotmUpgrader.INSTANCE.isRunning()) {
            return "upgrading HOTM";
        }
        if (MinecraftAccessor.getInstance().gui.screen() != null) {
            return "a screen is open";
        }
        return null;
    }

    public static boolean shouldReturnBack() {
        if (MineshaftHostBridgeFeature.INSTANCE.isEntry()) {
            return false;
        }
        if (MithrilGourmandHandler.INSTANCE.isRunning()) {
            return MithrilGourmandHandler.INSTANCE.isReadyPrimary();
        }
        return MiningMacroFeature.ENABLED
            && !PickaxeAbilityManager.INSTANCE.isStateSecondary()
            && !MiningStatsFetcher.INSTANCE.isEnabledAux()
            && !MiningMacroFeature.enabledPrimary;
    }

    public static void scheduleCampWarp(
        MiningMacroFeature owner,
        boolean shouldWarpCamp,
        boolean waitForColdReset,
        Function0<Unit> onDone
    ) {
        MiningMacroFeature.ENABLED_FALLBACK = true;
        MiningMacroFeature.ENABLED_EXTRA = false;
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(
            5,
            () -> executeCampWarpStep(owner, shouldWarpCamp, waitForColdReset, onDone)
        );
    }

    private static Unit executeCampWarpStep(
        MiningMacroFeature owner,
        boolean shouldWarpCamp,
        boolean waitForColdReset,
        Function0<Unit> onDone
    ) {
        if (shouldWarpCamp) {
            NebulaChatLogger.valueWithDefaults("/warp camp", false, 2, null);
        }
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            MiningMacroCoordinator::isAtCampSpawnAndReady,
            DurationKt.toDuration(3, DurationUnit.SECONDS),
            () -> retryCampWarp(owner, waitForColdReset, onDone),
            () -> onCampSpawnArrived(owner, waitForColdReset, onDone)
        );
        return Unit.INSTANCE;
    }

    private static boolean isAtCampSpawnAndReady() {
        BlockPos playerBlock = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer());
        return Objects.equals(playerBlock, DWARVEN_CAMP_SPAWN) && PathfindingMapCache.INSTANCE.isActive();
    }

    private static Unit retryCampWarp(MiningMacroFeature owner, boolean waitForColdReset, Function0<Unit> onDone) {
        NebulaChatLogger.processTextPrimary(owner.getMacroName(), "Failed to warp to camp, retrying...");
        scheduleCampWarp(owner, true, waitForColdReset, onDone);
        return Unit.INSTANCE;
    }

    private static Unit onCampSpawnArrived(MiningMacroFeature owner, boolean waitForColdReset, Function0<Unit> onDone) {
        if (!waitForColdReset) {
            MiningMacroFeature.ENABLED_FALLBACK = false;
            onDone.invoke();
            return Unit.INSTANCE;
        }
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            () -> MiningMacroFeature.ENABLED_EXTRA,
            DurationKt.toDuration(5, DurationUnit.SECONDS),
            () -> onColdResetTimeout(owner, onDone),
            () -> finishColdReset(onDone)
        );
        return Unit.INSTANCE;
    }

    private static Unit finishColdReset(Function0<Unit> onDone) {
        MiningMacroFeature.ENABLED_FALLBACK = false;
        MiningMacroFeature.ENABLED_EXTRA = false;
        onDone.invoke();
        return Unit.INSTANCE;
    }

    private static Unit onColdResetTimeout(MiningMacroFeature owner, Function0<Unit> onDone) {
        if (MiningStatsFetcher.INSTANCE.getCountPrimary() == 0) {
            NebulaChatLogger.processTextPrimary(owner.getMacroName(), "Could not detect cold reset text message!");
            return finishColdReset(onDone);
        }
        NebulaChatLogger.processTextSecondary(owner.getMacroName(), "Something went wrong while trying to reset cold!");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(owner, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public static void handlePostStatsFetch(MiningMacroFeature owner, boolean registerMineshaftBridge) {
        if (registerMineshaftBridge) {
            MineshaftHostBridgeFeature.INSTANCE.setSecondaryEntry(owner);
            return;
        }
        HotmPlannerConfig plannerConfig = (HotmPlannerConfig) MiningMacroFeature.SETTINGS.hotmPlanner.getValue();
        int minUpgrades = MiningMacroFeature.SETTINGS.getHotmMinUpgrades(owner).intValue();
        if (MiningMacroFeature.SETTINGS.getAutoHotmUpgrader(owner)
                && AutoHotmUpgrader.INSTANCE.isUnknown(plannerConfig.getHotmPlan(), minUpgrades)) {
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(
                plannerConfig.getHotmPlan(),
                () -> {
                    MiningMacroFeature.ENABLED = true;
                    return Unit.INSTANCE;
                }
            );
            return;
        }
        MiningMacroFeature.ENABLED = true;
    }

    public static boolean tryStartHotmUpgradeIfIdle(MiningMacroFeature owner) {
        if (!MiningMacroFeature.SETTINGS.getAutoHotmUpgrader(owner)) {
            return false;
        }
        MiningTargetController targetController = MiningMacroFeature.contextCached;
        if (targetController != null && targetController.getCurrentTarget() != null) {
            return false;
        }
        if (isAnyMiningSubSystemBusy(owner) || MinecraftAccessor.getInstance().gui.screen() != null) {
            return false;
        }
        HotmPlannerConfig plannerConfig = (HotmPlannerConfig) MiningMacroFeature.SETTINGS.hotmPlanner.getValue();
        int minUpgrades = MiningMacroFeature.SETTINGS.getHotmMinUpgrades(owner).intValue();
        if (!AutoHotmUpgrader.INSTANCE.isUnknown(plannerConfig.getHotmPlan(), minUpgrades)) {
            return false;
        }
        MiningMacroFeature.ENABLED = false;
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        InputController.INSTANCE.releaseAllInputs();
        AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(
            plannerConfig.getHotmPlan(),
            () -> {
                MiningMacroFeature.ENABLED = true;
                return Unit.INSTANCE;
            }
        );
        return true;
    }

    private static boolean isAnyMiningSubSystemBusy(MiningMacroFeature owner) {
        return BlockMiningController.INSTANCE.isRunning()
            || BlockMiningController.INSTANCE.isReadyPrimary()
            || MiningMacroFeature.enabledPrimary
            || MiningMacroFeature.ENABLED_SECONDARY
            || owner.getContextSecondaryAlt().isActivelyMining()
            || RouteExecutor.INSTANCE.isRunning()
            || PathfindingEngine.INSTANCE.hasPathfindingEngine()
            || EtherwarpExecutorTask.INSTANCE.isRunning()
            || PickaxeAbilityManager.INSTANCE.isStateSecondary();
    }

    public static boolean tryStartGourmand(MiningMacroFeature owner) {
        MithrilGourmandHandler.MithrilGourmandEntry entry = MiningMacroFeature.SETTINGS.gourmandEntry;
        if (!MithrilGourmandHandler.INSTANCE.canHandleMithrilGourmandEntry(entry)) {
            return false;
        }
        owner.clearRuntimeState();
        MithrilGourmandHandler.Ability ability = null;
        if (owner.getUsePickaxeAbility()) {
            ability = new MithrilGourmandHandler.Ability(
                owner.getBlueCheeseSwap(),
                owner.getMinPickobulusBlocks().intValue(),
                MiningMacroFeature.SETTINGS.getMinManaPercent(owner).doubleValue() / 100.0
            );
        }
        MithrilGourmandHandler.Refuel refuel = null;
        if (owner.getAutoRefuel()) {
            refuel = new MithrilGourmandHandler.Refuel(
                owner.getFuelThreshold().intValue(),
                owner.resolveContextForTask(null)
            );
        }
        MithrilGourmandHandler.Settings settings = new MithrilGourmandHandler.Settings(
            entry,
            MiningMacroFeature.index,
            MiningMacroFeature.contextFallback,
            owner.getTravelConfig(),
            ability,
            refuel,
            true
        );
        MithrilGourmandHandler.INSTANCE.executeNativeUnit(Unit.INSTANCE, settings);
        return true;
    }

    public static void startRouteExecution(MiningMacroFeature owner) {
        if (!MiningMacroFeature.enabledPrimary) {
            BlockMiningController.INSTANCE.applyEnabled(!owner.getSneak());
            BlockMiningController.INSTANCE.updateState();
        }
        MiningMacroFeature.enabledPrimary = true;
        MiningMacroFeature.cachePrimary.invalidateAll();
        NamedSettingOption routeOption = MiningMacroFeature.miningRoute;
        WalkSettings walkSettings = new WalkSettings(
            new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false, 127, null),
            false,
            resolveSneakPolicy(owner, owner.getSneak()),
            false,
            false,
            !MiningMacroFeature.SETTINGS.getUseWalkingRotations(owner),
            null,
            null,
            false,
            0.0,
            null,
            2010,
            null
        );
        PathfindingEngine.Settings pathSettings = new PathfindingEngine.Settings(resolveAnchorFocusVec(owner), false, walkSettings);
        EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings = buildRouteEtherwarpSettings(owner);
        RouteExecutor.INSTANCE.processTargetPrimary(
            routeOption,
            new RouteExecutor.RouteExecutorSettings(
                true,
                true,
                true,
                true,
                pathSettings,
                etherwarpSettings,
                MiningMacroFeature.SETTINGS.getItemPlaceRotationDurationMultiplier(owner).doubleValue(),
                MiningMacroFeature::updateStatePrimary,
                MiningMacroFeature::updateState
            )
        );
    }

    private static EtherwarpExecutorTask.EtherwarpSettings buildRouteEtherwarpSettings(MiningMacroFeature owner) {
        RotationSettings rotationSettings = new RotationSettings(
            MiningMacroFeature.SETTINGS.getEtherwarpRotationDurationMultiplier(owner).doubleValue()
        );
        int anchorMode = owner.getAnchorBlocksMode();
        boolean allowNoAnchor = (anchorMode >= 0 && anchorMode < 2)
            || !owner.getSkipWaypointsWithoutAnchors()
            || !MiningMacroFeature.miningRoute.resolveItems(RouteExecutor.INSTANCE.getCount()).isEmpty();
        return new EtherwarpExecutorTask.EtherwarpSettings(
            rotationSettings,
            owner.getSneak(),
            allowNoAnchor,
            false,
            false,
            null,
            false,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            32760,
            null
        );
    }

    public static Vec3 resolveAnchorFocusVec(MiningMacroFeature owner) {
        if (!owner.getRouteMode() || owner.getAnchorBlocksMode() != 2) {
            return null;
        }
        BlockPos firstAnchor = (BlockPos) CollectionsKt.firstOrNull(
            MiningMacroFeature.miningRoute.resolveItems(RouteExecutor.INSTANCE.getCount())
        );
        return firstAnchor != null ? WorldUtils.centerOf(firstAnchor) : null;
    }

    public static PathfindingEngine.SneakPolicy resolveSneakPolicy(MiningMacroFeature owner, boolean sneakEnabled) {
        if (!sneakEnabled) {
            return PathfindingEngine.SneakPolicy.NEVER;
        }
        RouteWaypoint currentWaypoint = RouteExecutor.INSTANCE.getWaypointNodePrimary();
        if (currentWaypoint != null && currentWaypoint.getPos().getY() < MinecraftAccessor.getPlayer().getBlockY() - 1) {
            return PathfindingEngine.SneakPolicy.NEVER;
        }
        return PathfindingEngine.SneakPolicy.ALWAYS;
    }

    public static boolean tryActivatePickaxeAbility(MiningMacroFeature owner) {
        if (!owner.getUsePickaxeAbility() || MiningMacroFeature.index == null) {
            return false;
        }
        if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != MiningMacroFeature.index) {
            return false;
        }
        boolean ready = PickaxeAbilityManager.INSTANCE.isCount(
            owner.getMinPickobulusBlocks().intValue(),
            MiningMacroFeature.SETTINGS.getMinManaPercent(owner).doubleValue() / 100.0,
            MiningMacroFeature.SETTINGS.getReach(owner).doubleValue(),
            state -> MiningMacroTargetEvaluator.matchesCurrentTargetState((BlockState) state)
        );
        if (!ready) {
            return false;
        }
        if (owner.getMiningTarget() == 6 && BlockMiningController.INSTANCE.isReadyPrimary()) {
            return true;
        }
        PickaxeAbilityManager.INSTANCE.processEnabled(
            owner.getBlueCheeseSwap(),
            () -> resetControllersForAbility(owner),
            () -> MiningMacroFeature.contextCached.clearTargets()
        );
        return true;
    }

    private static void resetControllersForAbility(MiningMacroFeature owner) {
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.applyEnabled(!owner.getSneak() && !owner.isReadySnapshot());
        BlockMiningController.INSTANCE.stopTask();
        RouteExecutor.INSTANCE.stopTask();
    }

    public static void tickDeployablePlacement(
        MiningMacroFeature owner,
        GlaciteLanternPlacer.MiningDeployableEntry deployableEntry
    ) {
        owner.getContextSecondaryAlt().tickMining();
        AbstractHeldItemAction.ActionResult result = deployableEntry.stepAction();
        if (!Objects.equals(result, AbstractHeldItemAction.ActionResult.Working.INSTANCE)) {
            MiningMacroFeature.contextActive = null;
            if (result instanceof AbstractHeldItemAction.ActionResult.Failed failed) {
                NebulaChatLogger.logText(owner.getMacroName(), "Deployable not placed: " + failed.getWhy());
            }
        }
    }

    public static BlockMiningController.MiningSettings buildMiningSettings(MiningMacroFeature owner) {
        return new BlockMiningController.MiningSettings(
            MiningMacroFeature.SETTINGS.getReach(owner).doubleValue(),
            owner.getMovement(),
            owner.getSneak(),
            MiningMacroFeature.SETTINGS.getPacketMining(owner),
            MiningMacroFeature.SETTINGS.getRotationDistanceThreshold(owner).floatValue(),
            MiningMacroFeature.SETTINGS.getSelectClosestRotations(owner),
            owner.getRotationDurationMultiplier().doubleValue()
        );
    }

    public static boolean onEnableMacro(MiningMacroFeature owner, boolean nativeStateValid) {
        MiningMacroFeature.count = owner.getMiningTarget();
        owner.resetTransientState();
        AutoHotmUpgrader.INSTANCE.processTargetSecondary();
        MiningMacroFeature.contextFallback = buildMiningSettings(owner);
        if (!nativeStateValid) {
            return false;
        }
        MiningMacroFeature.ENABLED = false;
        MiningMacroFeature.enabledFallback = false;
        MiningMacroFeature.enabled = true;
        MiningMacroFeature.scorePrimary = null;
        if (owner.getRouteMode()) {
            MiningMacroFeature.contextPrimary = RouteRenderingFeature.INSTANCE.getRouteData();
            boolean render = MiningMacroFeature.SETTINGS.getRenderRoute(owner);
            RouteRenderingFeature.INSTANCE.setRouteData(render ? MiningMacroFeature.miningRoute : null);
        }
        if (owner.getMiningTarget() == 6) {
            PristineDropTracker.INSTANCE.updateState();
        }
        return true;
    }

    public static void onDisableMacro(MiningMacroFeature owner) {
        AutoHotmUpgrader.INSTANCE.stopTask();
        RouteRenderingFeature.INSTANCE.setRouteData(MiningMacroFeature.contextPrimary);
        MiningMacroFeature.contextPrimary = null;
        MiningMacroFeature.miningRoute = null;
        HotbarSlotStack.INSTANCE.resetState();
        owner.resetTransientState();
        MiningMacroFeature.siteMiningSession.updateStateCurrent();
    }
}
