package zip.nebula.client.feature.qol;

import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.misc.FairySoulStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulAuraFeature;
import zip.nebula.client.feature.qol.fairysoul.FairySoulDataset;
import zip.nebula.client.feature.qol.fairysoul.FairySoulFoundStore;
import zip.nebula.client.feature.qol.fairysoul.FairySoulFoundStore.ApproachKind;
import zip.nebula.client.feature.qol.fairysoul.FairySoulFoundStore.Phase;
import zip.nebula.client.feature.qol.fairysoul.FairySoulFoundStore.SoulKey;
import zip.nebula.client.feature.qol.fairysoul.FairySoulNodeCatalog;
import zip.nebula.client.feature.qol.fairysoul.FairySoulRouteHelper;
import zip.nebula.client.feature.qol.fairysoul.FairySoulRouteHelper.GuideParseOutcome;
import zip.nebula.client.feature.qol.fairysoul.FairySoulRouteHelper.WaypointTargetSpec;
import zip.nebula.client.feature.qol.fairysoul.FairySoulSkipReason;
import zip.nebula.client.feature.qol.fairysoul.FairySoulWaypoint;
import zip.nebula.client.network.http.NativeHttpCacheClient;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

final class FairySoulMacroController {
    private static final int STUCK_IN_BLOCK_TICKS_LIMIT = 20;
    private static final double COLLISION_DEFLATE_EPSILON = 1.0E-7;
    private static final long ACTION_BAR_FRESHNESS_MS = 3000L;
    private static final double MANA_READY_RATIO = 0.6;
    private static final byte ROUTE_STATUS_RATE_LIMITED = 2;
    private static final byte ROUTE_STATUS_TRANSIENT_RETRY = 5;

    private FairySoulMacroController() {
    }

    static void onTickStart(FairySoulMacroFeature feature) {
        switch (FairySoulMacroFeature.entry) {
            case GUIDE -> tickGuideMenuPhase(feature);
            case WAITING -> {
            }
            case LIMITED -> {
                if (KotlinStdlib.durationCompare(
                    KotlinStdlib.valueTimeMarkElapsedNow(FairySoulMacroFeature.timestamp),
                    FairySoulMacroFeature.TIMESTAMP
                ) > 0) {
                    transitionPhase(feature, Phase.REQUEST);
                }
            }
            case TRAVEL -> tickTravelPhase(feature);
            case CLICK -> tickClickPhase(feature);
            case CONFIRM -> tickConfirmPhase(feature);
            case REQUEST -> tickRequestPhase(feature);
            case NEXT -> pollNextQueuedSoul(feature);
            case GO -> beginWaypointNavigation(feature);
            case ARRIVED -> {
                if (!FairySoulMacroFeature.fairySoulWaypoint.getStages().isEmpty()
                    && FairySoulMacroFeature.altEntry == ApproachKind.APPROACH) {
                    startWaypointStage(feature, 0);
                } else {
                    enterClickPhase(feature);
                }
            }
            case STAGE -> tickStageStepPhase(feature);
            case SPAWN -> feature.warpToIslandSpawn();
            case MANA -> {
                long manaWaitDuration = DurationKt.toDuration(feature.getManaWait().doubleValue(), DurationUnit.SECONDS);
                if (isManaRefilled()
                    || KotlinStdlib.durationCompare(
                        KotlinStdlib.valueTimeMarkElapsedNow(FairySoulMacroFeature.timestamp),
                        manaWaitDuration
                    ) > 0) {
                    beginWaypointNavigation(feature);
                }
            }
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private static void startWaypointStage(FairySoulMacroFeature feature, int stageIndex) {
        FairySoulWaypoint wp = FairySoulMacroFeature.fairySoulWaypoint;
        FairySoulNodeCatalog stageSpec = (FairySoulNodeCatalog) wp.getStages().get(stageIndex);
        FairySoulMacroFeature.count = stageIndex;
        FairySoulMacroFeature.fallbackEntry = FairySoulStep.COMPANION.createFromConfig(wp, stageSpec);
        if (FairySoulMacroFeature.fallbackEntry == null) {
            NebulaChatLogger.logText(
                feature.getMacroName(),
                "Soul " + wp.getId() + " has an unknown stage \"" + stageSpec.getName() + "\" or arguments " + stageSpec.getArgs()
            );
            skipCurrentSoul(feature, FairySoulSkipReason.UNREACHABLE);
            return;
        }
        NebulaChatLogger.logText(
            feature.getMacroName(),
            "Stage " + (stageIndex + 1) + "/" + wp.getStages().size() + " " + stageSpec.getName() + " started"
        );
        transitionPhase(feature, Phase.STAGE);
        FairySoulMacroFeature.timestamp = KotlinStdlib.monotonicMarkNow();
    }

    private static void requestIslandRouteAsync(FairySoulMacroFeature feature) {
        NativeHttpCacheClient.FairySoulRouteRequest req = FairySoulRouteHelper.buildRouteRequest(
            canUseAotv(),
            canUseEtherwarp(),
            hasSuperboomInInventory(),
            FairySoulMacroFeature.secondaryTrackedSet
        );
        if (FairySoulMacroFeature.valueTimeMark == null) {
            FairySoulMacroFeature.valueTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        }
        transitionPhase(feature, Phase.WAITING);
        NativeHttpCacheClient.INSTANCE.executeRequestAsync(
            req,
            (Function2) (status, dataset) -> {
                FairySoulMacroFeature.updateFairySoul(feature, ((Number) status).byteValue(), (FairySoulDataset) dataset);
                return Unit.INSTANCE;
            }
        );
    }

    private static void handleGuideScreenSynced(FairySoulMacroFeature feature, ScreenSyncTracker.NamedEntry syncedScreen) {
        GuideParseOutcome outcome = FairySoulRouteHelper.parseFairySoulsGuide(
            syncedScreen,
            FairySoulMacroFeature.secondaryTrackedSet
        );
        if (!outcome.anyIslandRecognized()) {
            abortGuideReading(feature, "no island in the guide");
            return;
        }
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        FairySoulMacroFeature.secondaryActive = true;
        if (!outcome.skippedIslandNames().isEmpty()) {
            String joined = CollectionsKt.joinToString(outcome.skippedIslandNames(), ", ", "", "", -1, "...", null);
            NebulaChatLogger.processText(feature.getMacroName(), "Skipping " + joined + ", all their fairy souls are found.");
        }
        transitionPhase(feature, Phase.REQUEST);
    }

    private static void tickTravelPhase(FairySoulMacroFeature feature) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean insideBlock = CollectionsKt.any(
            player.level().getBlockCollisions(player, player.getBoundingBox().deflate(COLLISION_DEFLATE_EPSILON))
        );
        FairySoulMacroFeature.altCount = insideBlock ? FairySoulMacroFeature.altCount + 1 : 0;
        if (FairySoulMacroFeature.altCount >= STUCK_IN_BLOCK_TICKS_LIMIT) {
            FairySoulMacroFeature.altCount = 0;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            NebulaChatLogger.logText(feature.getMacroName(), "Stuck in a block at " + player.blockPosition().toShortString());
            transitionPhase(feature, Phase.SPAWN);
            return;
        }
        long manaWalkDuration = DurationKt.toDuration(feature.getManaWait().doubleValue(), DurationUnit.SECONDS);
        if (FairySoulMacroFeature.active
            && KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(FairySoulMacroFeature.timestamp), manaWalkDuration) > 0) {
            FairySoulMacroFeature.active = false;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            transitionPhase(feature, Phase.GO);
            return;
        }
        FairySoulWaypoint wp = FairySoulMacroFeature.fairySoulWaypoint;
        if ((wp.getStages().isEmpty() || FairySoulMacroFeature.altEntry != ApproachKind.APPROACH)
            && (player.onGround() || player.isInLiquid())) {
            ArmorStand stand = feature.resolveArmorStand(wp);
            if (stand != null && player.isWithinEntityInteractionRange(stand, 0.0) && player.hasLineOfSight(stand)) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                transitionPhase(feature, Phase.ARRIVED);
                return;
            }
        }
        if (KotlinStdlib.durationCompare(
            KotlinStdlib.valueTimeMarkElapsedNow(FairySoulMacroFeature.timestamp),
            FairySoulMacroFeature.ALT_TIMEOUT_DURATION
        ) >= 0) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            String msg = "the travel took over " + KotlinStdlib.durationToString(FairySoulMacroFeature.ALT_TIMEOUT_DURATION);
            if (FairySoulMacroFeature.applyWithDefaults(feature, msg, null, 2, null)) {
                transitionPhase(feature, Phase.GO);
            }
        }
    }

    private static boolean hasRequiredTeleportForWaypoint(FairySoulWaypoint wp) {
        String req = wp.getRequires();
        if (Objects.equals(req, "aotv")) {
            return canUseAotv();
        }
        if (Objects.equals(req, "etherwarp")) {
            return canUseEtherwarp();
        }
        return true;
    }

    private static boolean strictlyRequiresManaTeleport(FairySoulWaypoint wp) {
        return !Objects.equals(wp.getRequires(), "none")
            && !Objects.equals(wp.getRequires(), "parkour")
            && !shouldAllowParkourForWaypoint(wp);
    }

    private static boolean shouldAllowParkourForWaypoint(FairySoulWaypoint wp) {
        return Objects.equals(wp.getRequires(), "parkour")
            || (wp.isParkourAlso() && !hasRequiredTeleportForWaypoint(wp));
    }

    private static void pollNextQueuedSoul(FairySoulMacroFeature feature) {
        FairySoulWaypoint next = FairySoulMacroFeature.pendingQueue.removeFirstOrNull();
        if (next == null) {
            transitionPhase(feature, Phase.REQUEST);
            return;
        }
        FairySoulMacroFeature.fairySoulWaypoint = next;
        FairySoulMacroFeature.altEntry = ApproachKind.APPROACH;
        beginWaypointNavigation(feature);
    }

    private static void tickRequestPhase(FairySoulMacroFeature feature) {
        if (!SkyBlockProfileTracker.INSTANCE.isFallbackActive() || !FairySoulFoundStore.INSTANCE.isStoreReady()) {
            if (KotlinStdlib.durationCompare(
                KotlinStdlib.valueTimeMarkElapsedNow(FairySoulMacroFeature.timestamp),
                FairySoulMacroFeature.EXTENDED_TIMEOUT_DURATION
            ) > 0) {
                failAndDisable(feature, "Couldn't tell the SkyBlock profile, which the found souls are kept for.");
            }
            return;
        }
        if (!FairySoulMacroFeature.secondaryActive && !FairySoulMacroFeature.altActive) {
            FairySoulMacroFeature.auxEntry = null;
            transitionPhase(feature, Phase.GUIDE);
            NebulaChatLogger.valueWithDefaults("/sbmenu", false, 2, null);
            return;
        }
        FairySoulDataset dataset = FairySoulMacroFeature.fairySoulDataset;
        if (dataset != null && Objects.equals(dataset.getIsland(), SkyBlockProfileTracker.INSTANCE.getEntry().getText())) {
            loadSoulDataset(feature, dataset);
            return;
        }
        requestIslandRouteAsync(feature);
    }

    static void beginWaypointNavigation(FairySoulMacroFeature feature) {
        FairySoulWaypoint wp = FairySoulMacroFeature.fairySoulWaypoint;
        if (wp.isSneak()) {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE,
                null, null, null, null, null, null, null, 95, null
            );
        }
        WaypointTargetSpec targetSpec = FairySoulRouteHelper.computeWaypointTarget(wp, FairySoulMacroFeature.altEntry);
        transitionPhase(feature, Phase.TRAVEL);
        SpatialTarget target = new VecPathTarget(targetSpec.targetPosition());
        PathTravelModes travelModes = FairySoulRouteHelper.resolveTravelModes(
            FairySoulMacroFeature.travelMode,
            FairySoulMacroFeature.fairySoulDataset,
            wp,
            FairySoulMacroFeature.active
        );
        PathfindingEngine.FallbackAction fallbackAction = PathfindingEngine.FallbackAction.FAIL;
        if (!strictlyRequiresManaTeleport(wp)) {
            Integer manaRetries = FairySoulMacroFeature.secondaryEntriesMap.get(wp.getId());
            if (manaRetries != null && manaRetries >= 2) {
                fallbackAction = PathfindingEngine.FallbackAction.WALK;
            }
        }
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            () -> onWaypointArrived(wp),
            reason -> onWaypointFailed(wp, (String) reason),
            null,
            targetSpec.arrivalRadius(),
            wp.getSecondaryPosition(),
            null,
            0.0,
            false,
            FairySoulMacroFeature.TIMEOUT_DURATION,
            FairySoulRouteHelper.createWalkSettings(shouldAllowParkourForWaypoint(wp)),
            null, null, null, null,
            fallbackAction,
            null,
            false,
            48356,
            null
        );
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            target,
            travelModes,
            FairySoulMacroFeature.travelMode.resolveTarget(settings),
            null,
            8,
            null
        );
    }

    private static boolean isActiveTravelCallback(FairySoulMacroFeature feature, FairySoulWaypoint wp) {
        return Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), feature)
            && FairySoulMacroFeature.entry == Phase.TRAVEL
            && FairySoulMacroFeature.fairySoulWaypoint == wp
            && !feature.isPaused();
    }

    private static void handleNotEnoughMana(FairySoulMacroFeature feature, FairySoulWaypoint wp) {
        int retries = FairySoulMacroFeature.secondaryEntriesMap.getOrDefault(wp.getId(), 0) + 1;
        FairySoulMacroFeature.secondaryEntriesMap.put(wp.getId(), retries);
        if (strictlyRequiresManaTeleport(wp)) {
            if (retries >= 3) {
                skipCurrentSoul(feature, FairySoulSkipReason.MANA);
            } else {
                transitionPhase(feature, Phase.MANA);
            }
        } else if (feature.getManaAction() == 1) {
            FairySoulMacroFeature.active = true;
            transitionPhase(feature, Phase.GO);
        } else {
            transitionPhase(feature, Phase.MANA);
        }
    }

    private static void handleNavigationFailure(FairySoulMacroFeature feature, FairySoulWaypoint wp, String reason) {
        if (Objects.equals(reason, "Not enough mana")) {
            handleNotEnoughMana(feature, wp);
            return;
        }
        if (StringsKt.startsWith(reason, "No plan", false)) {
            if (FairySoulMacroFeature.secondaryCount == null || FairySoulMacroFeature.secondaryCount != wp.getId()) {
                FairySoulMacroFeature.secondaryCount = wp.getId();
                transitionPhase(feature, Phase.SPAWN);
            } else {
                skipCurrentSoul(feature, FairySoulSkipReason.UNREACHABLE);
            }
            return;
        }
        if (FairySoulMacroFeature.applyWithDefaults(feature, "travel failed: " + reason, null, 2, null)) {
            transitionPhase(feature, Phase.GO);
        }
    }

    static boolean recordAttemptOrSkip(FairySoulMacroFeature feature, String failureMessage, FairySoulSkipReason skipReason) {
        FairySoulWaypoint wp = FairySoulMacroFeature.fairySoulWaypoint;
        int tries = FairySoulMacroFeature.entriesMap.getOrDefault(wp.getId(), 0) + 1;
        FairySoulMacroFeature.entriesMap.put(wp.getId(), tries);
        FairySoulDataset dataset = FairySoulMacroFeature.fairySoulDataset;
        List oneTryIds = dataset != null ? dataset.getOneTry() : CollectionsKt.emptyList();
        int maxTries = oneTryIds.contains(wp.getId()) ? 1 : 3;
        NebulaChatLogger.logText(
            feature.getMacroName(),
            "Soul " + wp.getId() + ": " + failureMessage + " (" + tries + "/" + maxTries + ")"
        );
        if (FairySoulMacroFeature.extraEntry != null) {
            FairySoulMacroFeature.extraEntry.processTarget();
        }
        FairySoulMacroFeature.extraEntry = null;
        FairySoulMacroFeature.altEntry = ApproachKind.APPROACH;
        if (tries >= maxTries) {
            skipCurrentSoul(feature, skipReason);
            return false;
        }
        return true;
    }

    private static void tickConfirmPhase(FairySoulMacroFeature feature) {
        if (KotlinStdlib.durationCompare(
            KotlinStdlib.valueTimeMarkElapsedNow(FairySoulMacroFeature.timestamp),
            FairySoulMacroFeature.AUX_TIMEOUT_DURATION
        ) >= 0 && recordAttemptOrSkip(feature, "no chat line after the click", FairySoulSkipReason.UNCONFIRMED)) {
            Phase next = FairySoulMacroFeature.fairySoulWaypoint.getStages().isEmpty() ? Phase.CLICK : Phase.GO;
            transitionPhase(feature, next);
        }
    }

    static void applyIslandDataset(FairySoulMacroFeature feature, byte statusByte, FairySoulDataset dataset) {
        if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), feature)
            || FairySoulMacroFeature.entry != Phase.WAITING
            || feature.isPaused()) {
            return;
        }
        if (statusByte == ROUTE_STATUS_RATE_LIMITED) {
            FairySoulMacroFeature.TIMESTAMP = FairySoulMacroFeature.DEFERRED_TIMEOUT_DURATION;
            FairySoulMacroFeature.valueTimeMark = null;
            transitionPhase(feature, Phase.LIMITED);
            return;
        }
        if (statusByte == ROUTE_STATUS_TRANSIENT_RETRY
            && FairySoulMacroFeature.valueTimeMark != null
            && KotlinStdlib.durationCompare(
                KotlinStdlib.valueTimeMarkElapsedNow(KotlinStdlib.valueTimeMarkUnbox(FairySoulMacroFeature.valueTimeMark)),
                FairySoulMacroFeature.CACHED_TIMEOUT_DURATION
            ) < 0) {
            FairySoulMacroFeature.TIMESTAMP = FairySoulMacroFeature.PENDING_TIMEOUT_DURATION;
            transitionPhase(feature, Phase.LIMITED);
            return;
        }
        FairySoulMacroFeature.valueTimeMark = null;
        if (dataset == null) {
            failAndDisable(feature, "The fairy soul routes are unavailable right now.");
        } else if (!Objects.equals(dataset.getIsland(), SkyBlockProfileTracker.INSTANCE.getEntry().getText())) {
            transitionPhase(feature, Phase.REQUEST);
        } else {
            FairySoulMacroFeature.fairySoulDataset = dataset;
            loadSoulDataset(feature, dataset);
        }
    }

    private static void tickClickPhase(FairySoulMacroFeature feature) {
        FairySoulWaypoint wp = FairySoulMacroFeature.fairySoulWaypoint;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ArmorStand stand = feature.resolveArmorStand(wp);
        if (stand == null) {
            if (KotlinStdlib.durationCompare(
                KotlinStdlib.valueTimeMarkElapsedNow(FairySoulMacroFeature.timestamp),
                FairySoulMacroFeature.SECONDARY_TIMEOUT_DURATION
            ) > 0) {
                skipCurrentSoul(feature, FairySoulSkipReason.UNCONFIRMED);
            }
            return;
        }
        if (KotlinStdlib.durationCompare(
            KotlinStdlib.valueTimeMarkElapsedNow(FairySoulMacroFeature.timestamp),
            FairySoulMacroFeature.FALLBACK_TIMEOUT_DURATION
        ) > 0) {
            if (FairySoulMacroFeature.applyWithDefaults(feature, "couldn't click the stand in time", null, 2, null)) {
                transitionPhase(feature, Phase.GO);
            }
            return;
        }
        if (!player.onGround() && !player.isInLiquid()) {
            return;
        }
        if (!player.isWithinEntityInteractionRange(stand, 0.0)) {
            if (FairySoulMacroFeature.altEntry == ApproachKind.SPOT
                && (wp.getApproach() != null || !wp.getStages().isEmpty())) {
                FairySoulMacroFeature.altEntry = ApproachKind.SOUL;
                transitionPhase(feature, Phase.GO);
            } else if (FairySoulMacroFeature.applyWithDefaults(feature, "out of reach of the stand", null, 2, null)) {
                transitionPhase(feature, Phase.GO);
            }
            return;
        }
        if (FairySoulMacroFeature.extraEntry == null) {
            FairySoulMacroFeature.extraEntry = RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new EntityAim(stand, player.entityInteractionRange()),
                new AimSettings(0.0, true, false, null, null, null, 61, null),
                false,
                4,
                null
            );
        }
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (hitResult instanceof EntityHitResult entityHit && Objects.equals(entityHit.getEntity(), stand)) {
            InputController.INSTANCE.leftClick();
        } else {
            boolean waitingForLos = player.hasLineOfSight(stand)
                && KotlinStdlib.durationCompare(
                    KotlinStdlib.valueTimeMarkElapsedNow(FairySoulMacroFeature.timestamp),
                    FairySoulMacroFeature.EXTRA_TIMEOUT_DURATION
                ) < 0;
            if (waitingForLos || !FairySoulAuraFeature.INSTANCE.canHandleArmorStand(stand, true)) {
                return;
            }
        }
        transitionPhase(feature, Phase.CONFIRM);
    }

    private static void loadSoulDataset(FairySoulMacroFeature feature, FairySoulDataset dataset) {
        FairySoulMacroFeature.pendingQueue.clear();
        if (!FairySoulMacroFeature.trackedSet.contains(dataset.getIsland())) {
            FairySoulMacroFeature.pendingQueue.addAll(
                FairySoulRouteHelper.filterAndSortRemainingSouls(
                    dataset,
                    FairySoulMacroFeature.altEntriesMap,
                    FairySoulMacroFeature.secondaryCount,
                    FairySoulMacroFeature.secondaryEntriesMap
                )
            );
        }
        if (!FairySoulMacroFeature.pendingQueue.isEmpty()) {
            FairySoulMacroFeature.secondaryEntry = SkyBlockProfileTracker.INSTANCE.getEntry();
            transitionPhase(feature, Phase.NEXT);
            return;
        }
        FairySoulMacroFeature.trackedSet.add(dataset.getIsland());
        SkyBlockProfileTracker.Stage nextIsland = FairySoulRouteHelper.findNextUnvisitedIsland(
            dataset,
            FairySoulMacroFeature.trackedSet
        );
        if (nextIsland != null) {
            feature.travelToIsland(nextIsland);
        } else {
            finishAllIslands(feature);
        }
    }

    private static void finishAllIslands(FairySoulMacroFeature feature) {
        String summary = FairySoulFoundStore.formatCompletionSummary(
            FairySoulMacroFeature.fairySoulDataset,
            FairySoulMacroFeature.altEntriesMap,
            FairySoulMacroFeature.fallbackCount,
            feature.getCount(),
            feature.getFairySoulSecondary()
        );
        NebulaChatLogger.processTextAlternate(feature.getMacroName(), summary);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(feature, MacroLifecycleManager.Mode.AUTOMATION);
    }

    private static void enterClickPhase(FairySoulMacroFeature feature) {
        if (FairySoulMacroFeature.altEntry == ApproachKind.APPROACH) {
            FairySoulMacroFeature.altEntry = ApproachKind.SPOT;
        }
        if (FairySoulMacroFeature.fairySoulWaypoint.isSneak()) {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE,
                null, null, null, null, null, true, null, 95, null
            );
        }
        transitionPhase(feature, Phase.CLICK);
    }

    private static void tickGuideMenuPhase(FairySoulMacroFeature feature) {
        if (KotlinStdlib.durationCompare(
            KotlinStdlib.valueTimeMarkElapsedNow(FairySoulMacroFeature.timestamp),
            FairySoulMacroFeature.LATEST_TIMEOUT_DURATION
        ) > 0) {
            abortGuideReading(feature, "timed out in \"" + SkyBlockMenuHelper.INSTANCE.getTextAlt() + "\"");
            return;
        }
        ScreenSyncTracker.NamedEntry syncedScreen = FairySoulMacroFeature.auxEntry;
        if (syncedScreen == null
            || !CooldownTimer.hasElapsedWithDefaults(FairySoulMacroFeature.PREVIOUS_TIMEOUT_DURATION, false, 1, null)) {
            return;
        }
        FairySoulMacroFeature.auxEntry = null;
        if (MinecraftAccessor.getPlayer().containerMenu.containerId != syncedScreen.getCount()) {
            return;
        }
        if (Objects.equals(syncedScreen.getText(), "Fairy Souls Guide")) {
            handleGuideScreenSynced(feature, syncedScreen);
            return;
        }
        String nextMenuItemName = FairySoulFoundStore.GUIDE_MENU_CHAIN.get(syncedScreen.getText());
        if (nextMenuItemName == null) {
            return;
        }
        Integer slotIdx = FairySoulRouteHelper.findMenuSlotByHoverName(syncedScreen, nextMenuItemName);
        if (slotIdx != null) {
            SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, slotIdx, 0, null, 4, null);
        } else {
            abortGuideReading(feature, "no \"" + nextMenuItemName + "\" in \"" + syncedScreen.getText() + "\"");
        }
    }

    private static void tickStageStepPhase(FairySoulMacroFeature feature) {
        FairySoulWaypoint wp = FairySoulMacroFeature.fairySoulWaypoint;
        if (FairySoulMacroFeature.fallbackEntry == null) {
            startWaypointStage(feature, FairySoulMacroFeature.count);
            return;
        }
        FairySoulStep step = FairySoulMacroFeature.fallbackEntry;
        boolean timedOut = KotlinStdlib.durationCompare(
            KotlinStdlib.valueTimeMarkElapsedNow(FairySoulMacroFeature.timestamp),
            FairySoulMacroFeature.ALT_TIMEOUT_DURATION
        ) > 0;
        FairySoulStep.StepStatus status = timedOut ? FairySoulStep.StepStatus.RETRY : step.tickStep();
        if (status == FairySoulStep.StepStatus.RUNNING) {
            return;
        }
        step.cancelStep();
        FairySoulMacroFeature.fallbackEntry = null;
        int idx = FairySoulMacroFeature.count;
        String stageName = ((FairySoulNodeCatalog) wp.getStages().get(idx)).getName();
        String stageLabel = "Stage " + (idx + 1) + "/" + wp.getStages().size() + " " + stageName;
        String skipSuffix = status == FairySoulStep.StepStatus.SKIP ? " (" + step.getStepType().getLabel() + ")" : "";
        NebulaChatLogger.logText(feature.getMacroName(), stageLabel + ": " + status + skipSuffix);

        switch (status) {
            case DONE -> {
                if (idx + 1 < wp.getStages().size()) {
                    startWaypointStage(feature, idx + 1);
                } else {
                    enterClickPhase(feature);
                }
            }
            case CLICKED -> transitionPhase(feature, Phase.CONFIRM);
            case RETRY -> {
                if (FairySoulMacroFeature.applyWithDefaults(feature, stageLabel + " failed", null, 2, null)) {
                    transitionPhase(feature, Phase.GO);
                }
            }
            case SKIP -> skipCurrentSoul(feature, step.getStepType());
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    static void clearCurrentWaypointState() {
        FairySoulMacroFeature.active = false;
        if (FairySoulMacroFeature.fairySoulWaypoint != null && FairySoulMacroFeature.fairySoulWaypoint.isSneak()) {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE,
                null, null, null, null, null, null, null, 95, null
            );
        }
        if (FairySoulMacroFeature.fallbackEntry != null) {
            FairySoulMacroFeature.fallbackEntry.cancelStep();
        }
        FairySoulMacroFeature.fallbackEntry = null;
        if (FairySoulMacroFeature.extraEntry != null) {
            FairySoulMacroFeature.extraEntry.processTarget();
        }
        FairySoulMacroFeature.extraEntry = null;
        FairySoulMacroFeature.fairySoulWaypoint = null;
    }

    static void skipCurrentSoul(FairySoulMacroFeature feature, FairySoulSkipReason skipReason) {
        FairySoulWaypoint wp = FairySoulMacroFeature.fairySoulWaypoint;
        FairySoulMacroFeature.altEntriesMap.put(
            new SoulKey(FairySoulMacroFeature.secondaryEntry.getText(), wp.getId()),
            skipReason
        );
        NebulaChatLogger.logText(
            feature.getMacroName(),
            "Skipping soul " + wp.getId() + " at " + wp.getPos() + ": " + skipReason.getLabel()
        );
        clearCurrentWaypointState();
        transitionPhase(feature, Phase.NEXT);
    }

    static boolean canUseAotv() {
        return FairySoulMacroFeature.travelMode.isStateInternal()
            && PathfindingEngine.INSTANCE.shouldPathfindingEngineNow();
    }

    static boolean canUseEtherwarp() {
        return FairySoulMacroFeature.travelMode.isState()
            && PathfindingEngine.INSTANCE.hasPathfindingEngineDirect();
    }

    static boolean hasSuperboomInInventory() {
        return SkyBlockMenuHelper.INSTANCE.findCount(FairySoulMacroFeature.SuperboomTntAction.COMPANION.getItems()) != null;
    }

    private static boolean isManaRefilled() {
        return System.currentTimeMillis() - ActionBarStatsParser.INSTANCE.getPrimaryTimestamp() <= ACTION_BAR_FRESHNESS_MS
            && ActionBarStatsParser.INSTANCE.getFallbackCount()
                >= ActionBarStatsParser.INSTANCE.getExtendedCount() * MANA_READY_RATIO;
    }

    private static void failAndDisable(FairySoulMacroFeature feature, String message) {
        NebulaChatLogger.processTextSecondary(feature.getMacroName(), message);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(feature, MacroLifecycleManager.Mode.ERROR);
    }

    private static void abortGuideReading(FairySoulMacroFeature feature, String reason) {
        NebulaChatLogger.logText(feature.getMacroName(), "Couldn't read the Fairy Souls Guide: " + reason);
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        FairySoulMacroFeature.altActive = true;
        transitionPhase(feature, Phase.REQUEST);
    }

    static void transitionPhase(FairySoulMacroFeature feature, Phase nextPhase) {
        if (FairySoulMacroFeature.entry != nextPhase) {
            NebulaChatLogger.logText(feature.getMacroName(), FairySoulMacroFeature.entry + " -> " + nextPhase);
            FairySoulMacroFeature.entry = nextPhase;
            FairySoulMacroFeature.timestamp = KotlinStdlib.monotonicMarkNow();
        }
    }

    private static void onWaypointArrived(FairySoulWaypoint wp) {
        if (isActiveTravelCallback(FairySoulMacroFeature.INSTANCE, wp)) {
            transitionPhase(FairySoulMacroFeature.INSTANCE, Phase.ARRIVED);
        }
    }

    private static Unit onWaypointFailed(FairySoulWaypoint wp, String reason) {
        if (isActiveTravelCallback(FairySoulMacroFeature.INSTANCE, wp)) {
            handleNavigationFailure(FairySoulMacroFeature.INSTANCE, wp, reason);
        }
        return Unit.INSTANCE;
    }
}
