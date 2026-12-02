package zip.nebula.client.feature.mining.mineshaft.nav;

import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftFailsafeGuard;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftGeometryHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftMovementCommand;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftSessionState;
import zip.nebula.client.feature.mining.vein.route.MiningWalkabilityGraph;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.LeapArcLeg;
import zip.nebula.client.util.pathfinding.engine.LeapSettings;
import zip.nebula.client.util.pathfinding.engine.NavDistanceField;
import zip.nebula.client.util.pathfinding.search.LeapPlan;
import zip.nebula.client.util.pathfinding.search.LeapRoutePlanner;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

@SuppressWarnings({"rawtypes", "unchecked"})
final class MineshaftLeapExecutionHelper {

    private static final String[] SILK_EDGE_IDS = new String[]{"SILK_EDGE_SWORD"};

    private MineshaftLeapExecutionHelper() {
    }

    static MineshaftMovementCommand tickIdlePhase(
            MineshaftLeapPlanner planner,
            ShaftFacts shaftFacts,
            long tick) {
        if (planner.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY && tick - planner.timestamp > 200L) {
            return MineshaftLeapPlanner.computeContext(planner, "no plan in 10 s", false, 2, null);
        }
        String blocker = planner.resolveBlockerReason(shaftFacts, tick);
        if (blocker != null) {
            return planner.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY
                    ? planner.spendWithReason(blocker, true)
                    : planner.idleOrHoldCommand();
        }
        if (planner.shortcutOption == MineshaftLeapPlanner.ShortcutOption.SHORTCUT) {
            if (planner.contextSecondary == null) {
                return planner.idleOrHoldCommand();
            }
            double estRemaining = planner.contextSecondary.estimateRemainingSeconds(
                    planner.resolveWalkSpeedBps(shaftFacts),
                    planner.currentPlayerSpot());
            if (estRemaining < 8.0) {
                return MineshaftLeapPlanner.computeContext(planner, "", false, 2, null);
            }
        }
        return tryInitializeRoutePlanner(planner, shaftFacts, tick);
    }

    private static MineshaftMovementCommand tryInitializeRoutePlanner(
            MineshaftLeapPlanner planner,
            ShaftFacts shaftFacts,
            long tick) {
        MineshaftSessionState voxelState = MineshaftLeapSimulationHelper.getOrBuildVoxelGrid(
                planner.contextPrimary.getFossilTracker(),
                3000000L);
        if (voxelState == null || !voxelState.isState()) {
            return planner.idleOrHoldCommand();
        }
        MineshaftLeapSimulationHelper.syncNextLoadedChunk(planner.contextPrimary.getFossilTracker());
        long startNs = System.nanoTime();
        boolean builtGraph = voxelState.getMineshaftNavigator().stepBuildReverseGraph(3000000L)
                && System.nanoTime() - startNs <= 500000L;
        if (!builtGraph) {
            return planner.idleOrHoldCommand();
        }
        if (planner.vec == null) {
            return MineshaftLeapPlanner.computeContext(planner, "no goal", false, 2, null);
        }
        ShaftPoint playerSpot = planner.currentPlayerSpot();
        if (planner.contextFallback == null) {
            planner.contextFallback = new NavDistanceField(
                    voxelState.getMineshaftNavigator(),
                    playerSpot,
                    MineshaftVectorUtil.toPointDto(planner.vec),
                    planner.distance);
            return planner.idleOrHoldCommand();
        }
        if (planner.shortcutOption == MineshaftLeapPlanner.ShortcutOption.SHORTCUT
                && planner.contextPrimary.getSpeedSampleTicks() < 60L) {
            return planner.idleOrHoldCommand();
        }
        createAndStartRoutePlanner(planner, shaftFacts, playerSpot, tick);
        return planner.idleOrHoldCommand();
    }

    private static void createAndStartRoutePlanner(
            MineshaftLeapPlanner planner,
            ShaftFacts shaftFacts,
            ShaftPoint playerSpot,
            long tick) {
        NavDistanceField updatedField = planner.contextFallback.withStartPosition(playerSpot);
        planner.contextFallback = updatedField;
        double speedBps = planner.resolveWalkSpeedBps(shaftFacts);
        boolean isShortcut = planner.shortcutOption == MineshaftLeapPlanner.ShortcutOption.SHORTCUT;
        Double baselineEstimate = isShortcut && planner.contextSecondary != null
                ? planner.contextSecondary.estimateRemainingSeconds(speedBps, playerSpot)
                : null;
        planner.contextExtra = new LeapRoutePlanner(
                updatedField,
                new MineshaftLeapSimulationHelper.PhysicsEvaluator(),
                playerSpot,
                MineshaftVectorUtil.toPointDto(planner.vec),
                new LeapSettings(speedBps, isShortcut),
                planner.createMobSafePointPredicate(shaftFacts),
                (Function1) point -> MineshaftLeapPlanner.matchesMineshaftLeapPlanner(planner, (ShaftPoint) point),
                baselineEstimate);
        planner.timestampPrimary = tick;
        planner.timestampSecondary = 0L;
        planner.phase = MineshaftLeapPlanner.Phase.PLAN;
    }

    static MineshaftMovementCommand tickPlanPhase(
            MineshaftLeapPlanner planner,
            ShaftFacts shaftFacts,
            long tick) {
        if (planner.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY && tick - planner.timestamp > 200L) {
            return MineshaftLeapPlanner.computeContext(planner, "no plan in 10 s", false, 2, null);
        }
        LeapRoutePlanner routePlanner = planner.contextExtra;
        if (routePlanner == null) {
            return MineshaftLeapPlanner.computeContext(planner, "no planner", false, 2, null);
        }
        long budgetNs = planner.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY ? 6000000L : 3000000L;
        long startNs = System.nanoTime();
        boolean finished = routePlanner.stepBudgeted(budgetNs);
        planner.timestampSecondary += System.nanoTime() - startNs;
        if (!finished) {
            return planner.idleOrHoldCommand();
        }
        return finishPlanSelection(planner, routePlanner, shaftFacts, tick);
    }

    private static MineshaftMovementCommand finishPlanSelection(
            MineshaftLeapPlanner planner,
            LeapRoutePlanner routePlanner,
            ShaftFacts shaftFacts,
            long tick) {
        LeapPlan selectedPlan = routePlanner.getSelectedPlan();
        long elapsedTicks = tick - planner.timestampPrimary + 1L;
        double elapsedMs = NebulaRuntime.computeDistance((double) planner.timestampSecondary / 1000000.0, 1);
        String statsSummary = routePlanner.getSimulationCount() + " arcs from "
                + routePlanner.getLaunchPointCount() + " launch cells in "
                + elapsedTicks + " ticks (" + elapsedMs + " ms)";
        String goalStr = BlockPos.containing(planner.vec).toShortString();
        if (selectedPlan == null) {
            String baselineStr = formatOptionalSeconds(routePlanner.getBaselineWalkSeconds());
            LeapPlan fastest = routePlanner.getFastestPlan();
            String bestSuffix = fastest != null
                    ? ", the best " + NebulaRuntime.computeDistance(fastest.getTotalSeconds(), 1) + " s"
                    : "";
            NebulaChatLogger.logText(
                    "Mineshaft",
                    "Leap: no plan to " + goalStr + ", walk " + baselineStr + bestSuffix + ", " + statsSummary);
            return MineshaftLeapPlanner.computeContext(planner, "no leap plan reaches it", false, 2, null);
        }
        if (planner.shortcutOption == MineshaftLeapPlanner.ShortcutOption.SHORTCUT
                && !isShortcutWorthTaking(planner, selectedPlan, shaftFacts)) {
            return MineshaftLeapPlanner.computeContext(planner, "", false, 2, null);
        }
        planner.contextAux = selectedPlan;
        planner.tickCounter = 0;
        String baselineStr = formatOptionalSeconds(selectedPlan.getBaselineWalkSeconds());
        String hopsFormatted = KotlinStringUtils.joinToString(
                selectedPlan.getHops(),
                " then ",
                (Function1) hop -> MineshaftLeapPlanner.computeText(planner, (LeapArcLeg) hop));
        double totalSec = NebulaRuntime.computeDistance(selectedPlan.getTotalSeconds(), 1);
        NebulaChatLogger.logText(
                "Mineshaft",
                "Leap: plan to " + goalStr + ": walk " + baselineStr + ", "
                        + hopsFormatted + ", " + totalSec + " s, " + statsSummary);
        return startOrAdvanceHop(planner, tick);
    }

    private static String formatOptionalSeconds(Double seconds) {
        return seconds != null ? NebulaRuntime.computeDistance(seconds, 1) + " s" : "none";
    }

    private static boolean isShortcutWorthTaking(
            MineshaftLeapPlanner planner,
            LeapPlan leapPlan,
            ShaftFacts shaftFacts) {
        if (planner.contextSecondary == null) {
            return false;
        }
        MineshaftSessionState sessionState = planner.contextPrimary.getFossilTracker().getClientClass();
        MiningWalkabilityGraph graph = sessionState != null ? sessionState.getMineshaftNavigator() : null;
        if (graph == null) {
            return false;
        }
        ShaftPoint playerSpot = planner.currentPlayerSpot();
        LeapArcLeg firstHop = (LeapArcLeg) leapPlan.getHops().get(0);
        Long startNode = graph.findNearestStandableNode(playerSpot.getX(), playerSpot.getY(), playerSpot.getZ());
        ShaftPoint launchPos = firstHop.getLaunchPos();
        Long launchNode = graph.findNearestStandableNode(launchPos.getX(), launchPos.getY(), launchPos.getZ());
        if (startNode == null || launchNode == null) {
            return false;
        }
        double walkDistToLaunch = 0.0;
        if (!startNode.equals(launchNode)) {
            Double forwardDist = (Double) graph.computeForwardDistances(startNode).get(launchNode);
            if (forwardDist == null) {
                return false;
            }
            walkDistToLaunch = forwardDist;
        }
        double speedBps = planner.resolveWalkSpeedBps(shaftFacts);
        double remainingWalkSec = planner.contextSecondary.estimateRemainingSeconds(speedBps, playerSpot);
        double adjustedPlanSec = leapPlan.getTotalSeconds() + (walkDistToLaunch - firstHop.getWalkDistance()) / speedBps;
        return adjustedPlanSec <= remainingWalkSec - Math.max(1.5, 0.2 * remainingWalkSec);
    }

    static MineshaftMovementCommand startOrAdvanceHop(MineshaftLeapPlanner planner, long tick) {
        planner.flag = null;
        planner.contextAlt = null;
        planner.contextActive = null;
        LeapArcLeg currentHop = planner.currentHopLeg();
        if (currentHop == null) {
            return planner.completeLeapSequence("no leg");
        }
        planner.distancePrimary = currentHop.getYaw();
        double distToLaunch = currentHop.getLaunchPos().horizontalDistanceTo(planner.currentPlayerSpot());
        if (planner.tickCounter == 0 && distToLaunch > 0.6) {
            planner.phase = MineshaftLeapPlanner.Phase.TO_LAUNCH;
            planner.timestampAux = tick + 60L + (long) (distToLaunch * 20.0);
            return new MineshaftMovementCommand.Walk(
                    MineshaftVectorUtil.toVec3(currentHop.getLaunchPos()),
                    computeLaunchAimTarget(currentHop));
        }
        return planner.transitionToPhase(MineshaftLeapPlanner.Phase.SETTLE, tick);
    }

    private static Vec3 computeLaunchAimTarget(LeapArcLeg hop) {
        Vec3 eyeBase = MineshaftVectorUtil.toVec3(hop.getLaunchPos())
                .add(0.0, (double) MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
        Vec3 lookOffset = new Rotation(hop.getYaw(), RangesKt.coerceAtLeast(hop.getLaunchPitch(), -80.0))
                .getPosition()
                .scale(100.0);
        return eyeBase.add(lookOffset);
    }

    static MineshaftMovementCommand tickToLaunchPhase(
            MineshaftLeapPlanner planner,
            ShaftFacts shaftFacts,
            long tick) {
        LeapArcLeg hop = planner.currentHopLeg();
        if (hop == null) {
            return planner.completeLeapSequence("no leg");
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean reachedLaunchCell = Objects.equals(planner.flag, Boolean.TRUE)
                || (hop.getLaunchPos().horizontalDistanceTo(planner.currentPlayerSpot()) <= 0.6
                        && Math.abs(player.getY() - hop.getLaunchPos().getY()) <= 0.6
                        && player.onGround()
                        && player.getDeltaMovement().horizontalDistanceSqr() < 4.0E-4);
        if (reachedLaunchCell) {
            planner.transitionToPhase(MineshaftLeapPlanner.Phase.SETTLE, tick);
            return tickSettlePhase(planner, shaftFacts, tick);
        }
        if (!Objects.equals(planner.flag, Boolean.FALSE) && tick < planner.timestampAux) {
            return new MineshaftMovementCommand.Walk(
                    MineshaftVectorUtil.toVec3(hop.getLaunchPos()),
                    computeLaunchAimTarget(hop));
        }
        String suffix = Objects.equals(planner.flag, Boolean.FALSE) ? "failed" : "took too long";
        return planner.abortLeap("the walk to the launch cell " + suffix);
    }

    static MineshaftMovementCommand tickSettlePhase(
            MineshaftLeapPlanner planner,
            ShaftFacts shaftFacts,
            long tick) {
        MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean settled = player.onGround() && player.getDeltaMovement().horizontalDistanceSqr() < 9.0E-6;
        Long lastStart = planner.contextPrimary.getLastLeapStartTick();
        long cooldownRemaining = lastStart != null ? lastStart + 24L - tick : 0L;
        String blocker = planner.resolveBlockerReason(shaftFacts, tick);
        if (cooldownRemaining <= 0L && blocker == null && !ActionLockRegistry.INSTANCE.isAnyLockActive()) {
            Integer swordSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(SILK_EDGE_IDS);
            if (swordSlot != null) {
                HotbarSlotStack.invokeWithDefaults(
                        HotbarSlotStack.INSTANCE,
                        swordSlot,
                        "MineshaftLeap",
                        null,
                        4,
                        null);
            }
        }
        if (!settled) {
            return tick - planner.timestampFallback < 10L
                    ? MineshaftMovementCommand.Hold.INSTANCE
                    : planner.abortLeap("couldn't stand still at the launch cell");
        }
        if (cooldownRemaining > 0L) {
            return MineshaftMovementCommand.Hold.INSTANCE;
        }
        if (blocker != null) {
            return planner.abortLeap(blocker);
        }
        return verifySettleTrajectoryAndEquip(planner, shaftFacts, tick);
    }

    private static MineshaftMovementCommand verifySettleTrajectoryAndEquip(
            MineshaftLeapPlanner planner,
            ShaftFacts shaftFacts,
            long tick) {
        LeapArcLeg hop = planner.currentHopLeg();
        if (hop == null) {
            return planner.completeLeapSequence("no leg");
        }
        MineshaftPathScore primaryScore = MineshaftLeapSimulationHelper.simulateFromPlayer(
                planner.distancePrimary,
                hop.getLaunchVerticalVelocity(),
                hop.isJumpBeforeLeap(),
                0);
        if (primaryScore == null || !isArcAcceptable(planner, hop, primaryScore)) {
            Double adjustedYaw = findAdjustedLaunchYaw(planner, hop);
            if (adjustedYaw == null) {
                String detail = primaryScore != null
                        ? "lands at " + primaryScore.getTargetPoint()
                        : "touches fluid or doesn't land";
                return planner.abortLeap(
                        "the leap from here " + detail + ", not near " + hop.getSimulatedArc().getTargetPoint());
            }
            planner.distancePrimary = adjustedYaw;
        }
        planner.transitionToPhase(MineshaftLeapPlanner.Phase.HAND, tick);
        return tickHandPhase(planner, shaftFacts, tick);
    }

    private static Double findAdjustedLaunchYaw(MineshaftLeapPlanner planner, LeapArcLeg hop) {
        if (hop.isJumpBeforeLeap()) {
            return null;
        }
        for (Object deltaObj : MineshaftLeapPlanner.itemsSecondary) {
            double candidateYaw = planner.distancePrimary + ((Number) deltaObj).doubleValue();
            MineshaftPathScore score = MineshaftLeapSimulationHelper.simulateFromPlayer(
                    candidateYaw,
                    hop.getLaunchVerticalVelocity(),
                    false,
                    0);
            if (score != null && isArcAcceptable(planner, hop, score)) {
                return candidateYaw;
            }
        }
        return null;
    }

    static boolean isArcAcceptable(
            MineshaftLeapPlanner planner,
            LeapArcLeg hop,
            MineshaftPathScore score) {
        if (score.getTotalDistance() > 16.0) {
            return false;
        }
        ShaftPoint simulatedTarget = hop.getSimulatedArc().getTargetPoint();
        boolean nearPlannedTarget = score.getTargetPoint().horizontalDistanceTo(simulatedTarget) <= 1.0
                && Math.abs(score.getTargetPoint().getY() - simulatedTarget.getY()) <= 0.6;
        if (nearPlannedTarget) {
            return true;
        }
        if (planner.contextFallback == null || hop.getRemainingWalkDistance() == null) {
            return false;
        }
        Double distFromLanding = planner.contextFallback.getDistanceTo(score.getTargetPoint());
        if (distFromLanding == null) {
            return false;
        }
        double speedBps = planner.resolveWalkSpeedBps(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt());
        double extraSeconds = (double) (score.getEffectiveTicks() - hop.getSimulatedArc().getEffectiveTicks()) / 20.0
                + (distFromLanding - hop.getRemainingWalkDistance()) / speedBps;
        if (extraSeconds > 1.0) {
            return false;
        }
        return !planner.isFinalHop() || planner.canWalkFromSpotToGoal(score.getTargetPoint());
    }

    static MineshaftMovementCommand tickHandPhase(
            MineshaftLeapPlanner planner,
            ShaftFacts shaftFacts,
            long tick) {
        Integer swordSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(SILK_EDGE_IDS);
        if (swordSlot == null) {
            return planner.abortLeap("no Silk-Edge Sword on the hotbar");
        }
        if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != swordSlot) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, swordSlot, "MineshaftLeap", null, 4, null);
            return tick - planner.timestampFallback > 20L
                    ? planner.abortLeap("the sword didn't come to hand")
                    : MineshaftMovementCommand.Hold.INSTANCE;
        }
        LeapArcLeg hop = planner.currentHopLeg();
        planner.items = hop.getLaunchVerticalVelocity() > 0.780000001
                ? CollectionsKt.listOf(Double.valueOf(hop.getLaunchPitch()))
                : MineshaftLeapPlanner.itemsPrimary;
        planner.tickCounterPrimary = 0;
        planner.transitionToPhase(MineshaftLeapPlanner.Phase.AIM, tick);
        return tickAimPhase(planner, shaftFacts, tick);
    }

    static MineshaftMovementCommand tickAimPhase(
            MineshaftLeapPlanner planner,
            ShaftFacts shaftFacts,
            long tick) {
        LeapArcLeg hop = planner.currentHopLeg();
        float pitch = (float) ((Number) planner.items.get(planner.tickCounterPrimary)).doubleValue();
        Rotation targetRot = new Rotation((float) Mth.wrapDegrees(planner.distancePrimary), pitch);
        RotationHandle handle = getOrAcquireAimHandle(planner, targetRot);
        if (!handle.isState()) {
            return tick - planner.timestampFallback > 40L
                    ? planner.abortLeap("the aim didn't settle")
                    : MineshaftMovementCommand.Hold.INSTANCE;
        }
        if (!InteractionChecks.plainRightClick(MinecraftAccessor.getInstance().hitResult)) {
            return advancePitchCandidateOrAbort(planner, tick);
        }
        if (!MinecraftAccessor.getPlayer().onGround()) {
            return planner.abortLeap("not on the ground at the launch");
        }
        String blocker = planner.resolveBlockerReason(shaftFacts, tick);
        if (blocker != null) {
            return planner.abortLeap(blocker);
        }
        if (hop.isJumpBeforeLeap()) {
            MovementController.OverrideClientInput.setOverridesDefault(
                    MovementController.OverrideClientInput.INSTANCE,
                    null,
                    null,
                    null,
                    null,
                    true,
                    null,
                    null,
                    111,
                    null);
            return planner.transitionToPhase(MineshaftLeapPlanner.Phase.JUMP, tick);
        }
        String trajectoryError = validatePreClickTrajectory(planner, hop, shaftFacts, 0);
        if (trajectoryError != null) {
            return planner.abortLeap(trajectoryError);
        }
        planner.armLeapClickWaitCondition(tick);
        return planner.transitionToPhase(MineshaftLeapPlanner.Phase.PACKET, tick);
    }

    private static RotationHandle getOrAcquireAimHandle(MineshaftLeapPlanner planner, Rotation targetRot) {
        if (planner.contextNext != null && planner.contextNext.isStateSecondary()) {
            return planner.contextNext;
        }
        RotationHandle handle = RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new ViewAim(targetRot, 0.5F),
                new AimSettings(MineshaftVectorUtil.getRotationSpeedModifier(), true, false, null, null, null, 60, null),
                false,
                4,
                null);
        planner.contextNext = handle;
        return handle;
    }

    private static MineshaftMovementCommand advancePitchCandidateOrAbort(MineshaftLeapPlanner planner, long tick) {
        if (planner.contextNext != null) {
            planner.contextNext.processTarget();
        }
        planner.contextNext = null;
        planner.tickCounterPrimary++;
        if (planner.tickCounterPrimary >= planner.items.size()) {
            return planner.abortLeap("the crosshair stays on something a right click would use");
        }
        planner.timestampFallback = tick;
        return MineshaftMovementCommand.Hold.INSTANCE;
    }

    static MineshaftMovementCommand tickJumpPhase(
            MineshaftLeapPlanner planner,
            ShaftFacts shaftFacts,
            long tick) {
        MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE,
                null,
                null,
                null,
                null,
                false,
                null,
                null,
                111,
                null);
        if (!planner.isAscendingInJump()) {
            return planner.abortLeap("the jump didn't start");
        }
        String trajectoryError = validatePreClickTrajectory(planner, planner.currentHopLeg(), shaftFacts, 2);
        if (trajectoryError != null) {
            return planner.abortLeap(trajectoryError);
        }
        planner.armLeapClickWaitCondition(tick);
        return planner.transitionToPhase(MineshaftLeapPlanner.Phase.PACKET, tick);
    }

    private static String validatePreClickTrajectory(
            MineshaftLeapPlanner planner,
            LeapArcLeg hop,
            ShaftFacts shaftFacts,
            int stepOffset) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double upVel = MineshaftGeometryHelper.INSTANCE.computeDistance((double) player.getXRot());
        MineshaftPathScore score = MineshaftLeapSimulationHelper.simulateFromPlayer(
                (double) player.getYRot(),
                upVel,
                hop.isJumpBeforeLeap(),
                stepOffset);
        if (score == null) {
            return "the leap from the click touches fluid or doesn't land";
        }
        if (!(Boolean) planner.createMobSafePointPredicate(shaftFacts).invoke(score.getTargetPoint())) {
            return "a mob stands where the leap from the click lands";
        }
        return isArcAcceptable(planner, hop, score)
                ? null
                : "the leap from the click lands at " + score.getTargetPoint()
                        + ", not near " + hop.getSimulatedArc().getTargetPoint();
    }

    static MineshaftMovementCommand tickPacketPhase(MineshaftLeapPlanner planner, long tick) {
        if (planner.elapsedMs == null) {
            return planner.abortLeap("the click didn't go out");
        }
        long clickTick = planner.elapsedMs;
        MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
        Long teleportTick = MineshaftFailsafeGuard.INSTANCE.findTeleportTickSince(clickTick);
        if (teleportTick != null) {
            if (planner.isFinalHop()) {
                HotbarSlotStack.INSTANCE.applyText("MineshaftLeap");
            }
            planner.contextCached = MineshaftCorpseDetector.INSTANCE.getContextSecondary();
            planner.timestampNext = teleportTick;
            planner.contextActive = MineshaftLeapSimulationHelper.simulateLandingArc(
                    MineshaftLeapSimulationHelper.createPlayerSimulator());
            if (planner.contextActive != null) {
                planner.contextAlt = planner.isFinalHopReachable()
                        ? planner.contextActive.getNearestPoint()
                        : planner.contextActive.getTargetPoint();
            } else {
                planner.contextAlt = null;
            }
            return planner.transitionToPhase(MineshaftLeapPlanner.Phase.FLIGHT, tick);
        }
        Long cooldownTick = MineshaftCorpseDetector.INSTANCE.getElapsedMsExtra();
        if (cooldownTick != null && cooldownTick >= clickTick) {
            MineshaftFailsafeGuard.INSTANCE.clearPendingLeap();
            planner.recordHopMetrics(null, "refused for the cooldown");
            return planner.abortLeap("the leap was refused for its cooldown");
        }
        if (tick - clickTick < 20L) {
            return MineshaftMovementCommand.Hold.INSTANCE;
        }
        planner.recordHopMetrics(null, "no velocity packet");
        return planner.abortLeap("no velocity packet in 20 ticks");
    }

    static MineshaftMovementCommand tickFlightPhase(MineshaftLeapPlanner planner, long tick) {
        MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean landed = tick - planner.timestampNext >= 2L
                && player.onGround()
                && (planner.isFinalHopReachable() || player.getDeltaMovement().horizontalDistanceSqr() < 9.0E-6);
        if (!landed && tick - planner.timestampNext < 100L) {
            return MineshaftMovementCommand.Hold.INSTANCE;
        }
        ShaftPoint actualSpot = planner.currentPlayerSpot();
        Double errorDist = planner.contextAlt != null ? planner.contextAlt.distanceTo(actualSpot) : null;
        Object predictedDisplay = planner.contextAlt != null ? planner.contextAlt : "none";
        String offSuffix = errorDist != null ? " (off " + NebulaRuntime.computeDistance(errorDist, 1) + ")" : "";
        long packetDelay = planner.timestampNext - (planner.elapsedMs != null ? planner.elapsedMs : planner.timestampNext);
        String landingSuffix = landed ? "" : ", no landing seen";
        NebulaChatLogger.logText(
                "Mineshaft",
                "Leap: landed " + actualSpot + ", predicted " + predictedDisplay
                        + offSuffix + ", packet after " + packetDelay + " ticks" + landingSuffix);
        String outcomeLabel = landed ? "landed" : "no landing seen";
        planner.recordHopMetrics(actualSpot, outcomeLabel);
        planner.tickCounterSecondary++;
        LeapArcLeg currentHop = planner.currentHopLeg();
        boolean canContinueNextHop = planner.tickCounter + 1 < planner.contextAux.getHops().size()
                && landed
                && currentHop.getSimulatedArc().getTargetPoint().horizontalDistanceTo(actualSpot) <= 1.0;
        if (canContinueNextHop) {
            planner.tickCounter++;
            return startOrAdvanceHop(planner, tick);
        }
        return planner.completeLeapSequence(outcomeLabel);
    }

    static String formatHopDescription(LeapArcLeg hop) {
        String style = hop.isJumpBeforeLeap() ? "jump" : "standing";
        double walkDist = NebulaRuntime.computeDistance(hop.getWalkDistance(), 1);
        double yaw = NebulaRuntime.computeDistance(hop.getYaw(), 1);
        double upVel = NebulaRuntime.computeDistance(hop.getLaunchVerticalVelocity(), 1);
        Double remaining = hop.getRemainingWalkDistance();
        String remainingSuffix = remaining != null
                ? NebulaRuntime.computeDistance(remaining, 1) + " blocks on"
                : "no walk on";
        return style + " leap from " + hop.getLaunchPos()
                + " after " + walkDist + " blocks, yaw " + yaw
                + ", up " + upVel + ", lands " + hop.getSimulatedArc().getTargetPoint()
                + " after " + hop.getSimulatedArc().getWalkTicks() + " ticks, " + remainingSuffix;
    }
}
