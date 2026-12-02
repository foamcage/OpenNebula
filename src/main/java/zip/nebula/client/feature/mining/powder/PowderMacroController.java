package zip.nebula.client.feature.mining.powder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsRegion;
import zip.nebula.client.feature.mining.PowderMacroFeature;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class PowderMacroController {

    private PowderMacroController() {
    }

    public static String[] collectRegionLabels() {
        Iterable entries = CrystalHollowsRegion.getEntries();
        List<String> labels = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(entries, 10));
        for (Object item : entries) {
            labels.add(((CrystalHollowsRegion) item).getLabel());
        }
        return labels.toArray(new String[0]);
    }

    public static boolean isHostileCrystalMob(Player player, LivingEntity entity) {
        if (Objects.equals(entity, player) || !entity.isAlive()) {
            return false;
        }
        if (entity instanceof ArmorStand || entity instanceof Animal) {
            return false;
        }
        if (entity instanceof Player otherPlayer && MobHeadTextureUtil.matchesPlayerPrimary(otherPlayer)) {
            return false;
        }
        return !PowderMacroFeature.INSTANCE.hasMobLevelNametag(entity);
    }

    public static boolean isLookingAtBlock(BlockPos pos) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        return hitResult instanceof BlockHitResult blockHitResult
            && RaycastUtil.INSTANCE.didHitBlock(blockHitResult, pos);
    }

    public static void handleHazardAhead(PowderMacroFeature self, PowderTunnelScanner.ForwardHazard hazard) {
        NebulaChatLogger.logText(self.getMacroName(), hazard + " ahead, looking for stone to turn into");
        PowderMacroFeature.stopTunnelMiningWithDefaults(self, false, 1, null);
    }

    public static boolean isBlockWithinTunnelLane(Vec3 laneDirection, BlockPos pos) {
        double lateralDist = PowderMacroFeature.INSTANCE.computeLateralDistanceFromLane(
            (double) pos.getX() + 0.5, (double) pos.getZ() + 0.5, laneDirection
        );
        return Math.abs(lateralDist) <= PowderMacroFeature.INSTANCE.getEffectiveTunnelWidth() / 2.0
            && !PowderMacroFeature.VISITED_TUNNEL_CELLS.containsKey(pos)
            && !PowderTunnelScanner.INSTANCE.isRefusedBlock(pos);
    }

    public static void shiftAllCooldowns(long deltaDuration) {
        CooldownTimer[] timers = new CooldownTimer[] {
            PowderMacroFeature.ACTION_STEP_COOLDOWN,
            PowderMacroFeature.HEADING_ANCHOR_COOLDOWN,
            PowderMacroFeature.ELEVATION_DRIFT_COOLDOWN,
            PowderMacroFeature.HOTM_UPGRADE_COOLDOWN
        };
        for (CooldownTimer timer : timers) {
            timer.shiftMarkForward(deltaDuration);
        }
    }

    public static boolean isPlayerGroundedInTunnel() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return player.onGround()
            && !MinecraftAccessor.getLevel().noCollision(player, player.getBoundingBox().move(0.0, -0.05, 0.0));
    }

    public static void recordTurnHeading(double headingYaw, long nowMs, long ttlMs) {
        Function1 expirationCheck = pair -> PowderMacroFeature.isRecentHeadingExpired(nowMs, (Pair) pair);
        PowderMacroFeature.RECENT_TURN_HEADINGS.removeIf(
            (Predicate) entry -> PowderMacroFeature.testPendingBreakPredicate(expirationCheck, entry)
        );
        PowderMacroFeature.RECENT_TURN_HEADINGS.add(TuplesKt.to(headingYaw, nowMs + ttlMs));
    }

    public static void rotateToBlock(BlockPos pos, double durationMultiplier, Runnable onComplete) {
        PowderMacroFeature.activeRotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(pos),
            new AimSettings(durationMultiplier, onComplete),
            false,
            4,
            null
        );
    }

    public static void abandonTreasureChest(PowderMacroFeature self, String reason, BlockPos pos) {
        NebulaChatLogger.logText(self.getMacroName(), "Chest at " + pos + " is a dead end (" + reason + "), abandoning it");
        self.onChestInteractionStarted(pos);
    }

    public static double computeSwaySmoothing(PowderMacroFeature self) {
        double bound = Math.min(0.3, (self.getStandDistance().getMax() - self.getStandDistance().getMin()) / 4.0);
        return bound > 0.0 ? Random.Default.nextDouble(-bound, bound) : 0.0;
    }

    public static Pair computeSwayOscillation(PowderMacroFeature self) {
        double omega = (Math.PI * 2.0) / RangesKt.coerceAtLeast(self.getSweepTime().doubleValue(), 0.1);
        double reachAngle = self.getEffectiveMiningReach();
        return TuplesKt.to(
            RangesKt.coerceAtLeast(reachAngle * omega, 120.0),
            RangesKt.coerceAtLeast(reachAngle * omega * omega * 0.5, 600.0)
        );
    }

    public static boolean isHandlingMenuScreen(PowderMacroFeature self) {
        PowderMacroFeature.PowderMacroState state = self.getCurrentState();
        boolean miningOrDiggingOrEscaping = state == PowderMacroFeature.PowderMacroState.MINING
            || state == PowderMacroFeature.PowderMacroState.DIGGING
            || state == PowderMacroFeature.PowderMacroState.ESCAPING;
        if (MinecraftAccessor.getInstance().gui.screen() != null && miningOrDiggingOrEscaping) {
            return true;
        }
        return state == PowderMacroFeature.PowderMacroState.MINING && RotationController.INSTANCE.isStateSecondary();
    }

    public static void warpOutOfMagmaFields(PowderMacroFeature self) {
        NebulaChatLogger.processText(self.getMacroName(), "Reached the Magma Fields, warping out");
        SkyblockMacroBase.swapLobbyWithDefaults(self, null, null, null, 7, null);
    }

    public static PowderTunnelScanner.MiningSpot findNearestEscapeSpot(PowderMacroFeature self) {
        return PowderTunnelScanner.INSTANCE.findNearestMiningSpot(
            MinecraftAccessor.getPlayer().blockPosition(),
            (Function1) pos -> PowderMacroFeature.invokeIsEscapeSpotValid(self, (BlockPos) pos),
            (Function1) vec -> PowderMacroFeature.isSpotInsideBiomeForTurn((Vec3) vec)
        );
    }

    public static Unit onWalkToChestFailed(BlockPos pos) {
        NebulaChatLogger.logText(PowderMacroFeature.INSTANCE.getMacroName(), "Failed to reach treasure chest, giving it up");
        PowderMacroFeature.INSTANCE.onChestInteractionStarted(pos);
        return Unit.INSTANCE;
    }

    public static boolean shouldEscapeMagmaFields(PowderMacroFeature self) {
        return self.getLeaveMagmaFields()
            && Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Magma Fields")
            && PowderMacroFeature.SOLID_MINABLE_BLOCKS.contains(self.getCurrentState());
    }

    public static void stopAllMovementAndMining(PowderMacroFeature self) {
        self.resetMovementController();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
    }

    public static double getEffectiveMiningReach(PowderMacroFeature self) {
        double reach = RangesKt.coerceAtLeast(
            PowderMacroFeature.measuredMiningReach != null ? PowderMacroFeature.measuredMiningReach : 4.5,
            1.0
        );
        return Math.min(70.0, Math.toDegrees(Math.atan(self.getEffectiveTunnelWidth() / 2.0 / reach)));
    }

    public static void walkToEscapeSpot(PowderMacroFeature self, PowderTunnelScanner.MiningSpot spot) {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return;
        }
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            () -> PowderMacroFeature.onEscapeWalkCompleted(spot),
            (Function1) reason -> PowderMacroFeature.onEscapeWalkFailed(spot, (String) reason)
        );
        self.startWalkToPoint(WorldUtils.bottomCenterOf(spot.getFeet()), 5.0, settings);
    }

    public static void cancelActiveRotation() {
        if (PowderMacroFeature.activeRotationHandle != null) {
            PowderMacroFeature.activeRotationHandle.processTarget();
        }
        PowderMacroFeature.activeRotationHandle = null;
        PowderMacroFeature.lockedChestBlockPos = null;
    }

    public static void startTravelTask(
        PowderMacroFeature.CrystalHollowsTravelTask task,
        Function0 onSuccess,
        Function1 onFailure
    ) {
        PowderMacroFeature feature = PowderMacroFeature.INSTANCE;
        if (PowderMacroFeature.isCombatEngaged()) {
            NebulaChatLogger.processText(feature.getMacroName(), "Travelling with /warp ch");
            executeTravelRoute(
                task,
                PowderMacroFeature.getDEFAULT_RETURN_ROUTE(),
                onSuccess,
                () -> failWarpToCrystalHollows(onFailure)
            );
            return;
        }
        CrystalHollowsRegion region = (CrystalHollowsRegion) CrystalHollowsRegion.getEntries().get(
            PowderMacroFeature.getSelectedToolSlot(feature)
        );
        NebulaChatLogger.processText(feature.getMacroName(), "Travelling to " + region + " through the Nucleus");
        ClientEventBus.processPayloadPrimary(task);
        executeTravelRoute(
            task,
            PowderMacroFeature.invokeCreateAreaReturnRoute(feature, region),
            onSuccess,
            () -> onNucleusRouteFailed(task, onSuccess, onFailure)
        );
    }

    public static void executeTravelRoute(
        PowderMacroFeature.CrystalHollowsTravelTask task,
        NamedSettingOption routeOption,
        Function0 onSuccess,
        Function0 onFailure
    ) {
        RouteExecutor.INSTANCE.processTarget();
        Runnable successCallback = () -> {
            ClientEventBus.processPayload(task);
            onSuccess.invoke();
        };
        Runnable failureCallback = () -> {
            TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, () -> {
                ClientEventBus.processPayload(task);
                return Unit.INSTANCE;
            });
            onFailure.invoke();
        };
        RouteExecutor.INSTANCE.processTarget(
            routeOption,
            new RouteExecutor.RouteExecutorSettings(false, true, successCallback, failureCallback)
        );
    }

    public static void cancelTravelTask(PowderMacroFeature.CrystalHollowsTravelTask task) {
        task.cancelled = true;
        ClientEventBus.processPayload(task);
        RouteExecutor.INSTANCE.stopTask();
    }

    public static void onTravelChatReceive(ChatEvent.Receive receive) {
        String message = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (message.startsWith("You haven't unlocked this fast travel destination")) {
            PowderMacroFeature.setIsCombatEngaged(true);
        }
    }

    private static Unit onNucleusRouteFailed(
        PowderMacroFeature.CrystalHollowsTravelTask task,
        Function0 onSuccess,
        Function1 onFailure
    ) {
        NebulaChatLogger.processTextPrimary(
            PowderMacroFeature.INSTANCE.getMacroName(),
            "Nucleus travel failed, using /warp ch instead"
        );
        TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, () -> {
            if (!task.cancelled) {
                executeTravelRoute(
                    task,
                    PowderMacroFeature.getDEFAULT_RETURN_ROUTE(),
                    onSuccess,
                    () -> failWarpToCrystalHollows(onFailure)
                );
            }
            return Unit.INSTANCE;
        });
        return Unit.INSTANCE;
    }

    private static Unit failWarpToCrystalHollows(Function1 onFailure) {
        onFailure.invoke("Failed to warp to the Crystal Hollows");
        return Unit.INSTANCE;
    }
}
