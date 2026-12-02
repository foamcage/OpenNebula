package zip.nebula.client.feature.combat.weapons.melee;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.GroupingKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.weapons.MeleeMovementPlanner;
import zip.nebula.client.feature.combat.weapons.melee.MeleeMovementModels.Candidate;
import zip.nebula.client.feature.combat.weapons.melee.MeleeMovementModels.RejectionReasonGrouping;
import zip.nebula.client.feature.combat.weapons.melee.MeleeMovementModels.ScoredCandidate;
import zip.nebula.client.feature.combat.weapons.melee.MeleeMovementModels.SearchSession;
import zip.nebula.client.feature.combat.weapons.melee.MeleeMovementModels.SimulationResult;
import zip.nebula.client.feature.combat.weapons.melee.MeleeMovementModels.TargetAxisFrame;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class MeleeCandidateSimulator {

    private MeleeCandidateSimulator() {
    }

    public static List<Candidate> generateCandidates(
        MeleeMovementPlanner.PlanRequest request,
        boolean finePulse,
        boolean needsBrake,
        boolean holdSneak,
        boolean insideMinBand,
        List<Integer> pulseDurations
    ) {
        List<Candidate> builder = CollectionsKt.createListBuilder();
        boolean baseSneak = request.isForceSneak() || holdSneak;
        boolean allowStrafe = request.getWaypointOverride() != null && !request.isSpacingOnly();
        boolean backwardSneak = request.isForceSneak() || request.isPreferSneak();

        builder.add(new Candidate(0, 0, false, baseSneak, 0));
        addStandardFootworkCandidates(
            request,
            finePulse,
            insideMinBand,
            baseSneak,
            allowStrafe,
            backwardSneak,
            pulseDurations,
            builder
        );

        if (holdSneak) {
            addUnsneakedForwardAlternatives(insideMinBand, allowStrafe, pulseDurations, builder);
        }
        if (!baseSneak && needsBrake && request.isAllowBrakeSneak()) {
            addBrakeSneakCandidates(insideMinBand, allowStrafe, builder);
        }
        return CollectionsKt.build(builder);
    }

    private static void addStandardFootworkCandidates(
        MeleeMovementPlanner.PlanRequest request,
        boolean finePulse,
        boolean insideMinBand,
        boolean baseSneak,
        boolean allowStrafe,
        boolean backwardSneak,
        List<Integer> pulseDurations,
        List<Candidate> out
    ) {
        for (Pair pair : (Iterable<Pair>) SlayerFootworkController.COMPANION.getItems()) {
            int forward = ((Number) pair.component1()).intValue();
            int strafe = ((Number) pair.component2()).intValue();
            if ((forward < 0 && !request.isAllowBackward())
                || (strafe != 0 && !allowStrafe)
                || (forward > 0 && insideMinBand)) {
                continue;
            }

            boolean sneak = forward < 0 ? backwardSneak : baseSneak;
            boolean sprint = forward > 0 && !sneak;
            out.add(new Candidate(forward, strafe, sprint, sneak, 0));
            for (int pulse : pulseDurations) {
                out.add(new Candidate(forward, strafe, sprint, sneak, pulse));
            }
            if (sprint) {
                for (int pulse : pulseDurations) {
                    out.add(new Candidate(forward, strafe, false, false, pulse));
                }
            }
            if (finePulse && forward >= 0) {
                out.add(new Candidate(forward, strafe, false, baseSneak, 1));
            }
        }
    }

    private static void addUnsneakedForwardAlternatives(
        boolean insideMinBand,
        boolean allowStrafe,
        List<Integer> pulseDurations,
        List<Candidate> out
    ) {
        for (Pair pair : (Iterable<Pair>) SlayerFootworkController.COMPANION.getItems()) {
            int forward = ((Number) pair.component1()).intValue();
            int strafe = ((Number) pair.component2()).intValue();
            if (forward < 0 || (strafe != 0 && !allowStrafe) || (forward > 0 && insideMinBand)) {
                continue;
            }
            out.add(new Candidate(forward, strafe, false, false, 0));
            out.add(new Candidate(forward, strafe, false, false, 1));
            for (int pulse : pulseDurations) {
                out.add(new Candidate(forward, strafe, false, false, pulse));
            }
            if (forward > 0) {
                out.add(new Candidate(forward, strafe, true, false, 0));
            }
        }
    }

    private static void addBrakeSneakCandidates(boolean insideMinBand, boolean allowStrafe, List<Candidate> out) {
        out.add(new Candidate(0, 0, false, true, 0));
        for (Pair pair : (Iterable<Pair>) SlayerFootworkController.COMPANION.getItems()) {
            int forward = ((Number) pair.component1()).intValue();
            int strafe = ((Number) pair.component2()).intValue();
            if (forward >= 0 && (strafe == 0 || allowStrafe) && (forward <= 0 || !insideMinBand)) {
                out.add(new Candidate(forward, strafe, false, true, 0));
                out.add(new Candidate(forward, strafe, false, true, 4));
            }
        }
    }

    public static String checkSafetyViolation(
        MeleeMovementPlanner planner,
        SearchSession session,
        PlayerPhysicsSimulator sim
    ) {
        if (!(Math.abs(sim.getDistanceSecondary()) <= Double.MAX_VALUE)
            || !(Math.abs(sim.getDistanceAlternate()) <= Double.MAX_VALUE)
            || !(Math.abs(sim.getDistanceInternal()) <= Double.MAX_VALUE)) {
            return "non-finite";
        }

        ClientLevel level = MinecraftAccessor.getLevel();
        BlockPos blockPos = BlockPos.containing(sim.getPosition());
        if (!level.isLoaded(blockPos)) {
            return "unloaded";
        }
        if (sim.getDistanceAlternate() < (double) level.getMinY()) {
            return "void";
        }
        if (session.getReferenceGroundY() - sim.getDistanceAlternate() > session.getMaxAllowedDrop()) {
            return "drop";
        }

        boolean shallowFluidAllowed = session.getRequest().isAllowShallowWater()
            && !sim.isStateSecondary()
            && level.getFluidState(blockPos.below()).isEmpty();
        if (!session.isStartedInFluid() && sim.isStatePrimary() && !shallowFluidAllowed) {
            return "fluid";
        }
        if (session.isAvoidHazards() && JumpTrajectorySimulator.INSTANCE.isWorldLevel(level, sim.getBoundingBox())) {
            return "hazard";
        }
        if (!((Boolean) planner.positionAllowedPredicate.invoke(sim.getPosition()))) {
            return "blacklisted";
        }
        return null;
    }

    public static SimulationResult simulateCandidate(
        MeleeMovementPlanner planner,
        SearchSession session,
        Candidate candidate,
        float yawPerturbation
    ) {
        PlayerPhysicsSimulator sim = session.getStartPose().getPositionPrimary();
        SimulationResult result = new SimulationResult(candidate);
        LivingEntity entity = session.getRequest().getTarget().getEntity();
        float currentYaw = sim.getFactorAlt() + yawPerturbation;
        int predictionIndex = 0;

        for (WalkPathExecutor.Controls committed : session.getCommittedInputs()) {
            sim.setFactor(currentYaw);
            committed.applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
            result.setSimulatedTicks(result.getSimulatedTicks() + 1);
            String violation = checkSafetyViolation(planner, session, sim);
            result.setRejectionReason(violation);
            if (violation != null) {
                return result;
            }
            Vec3 nextTargetCenter = session.getPredictedTargetPositions().get(++predictionIndex)
                .add(0.0, (double) entity.getBbHeight() / 2.0, 0.0);
            currentYaw = stepYawTowardTarget(currentYaw, sim, nextTargetCenter);
        }

        if (!simulateHorizonSteps(planner, session, candidate, sim, result, entity, currentYaw, predictionIndex)) {
            return result;
        }
        settleAirborneTail(planner, session, candidate, sim, result);
        return result;
    }

    private static boolean simulateHorizonSteps(
        MeleeMovementPlanner planner,
        SearchSession session,
        Candidate candidate,
        PlayerPhysicsSimulator sim,
        SimulationResult result,
        LivingEntity entity,
        float initialYaw,
        int basePredictionIndex
    ) {
        MeleeMovementPlanner.PlanRequest request = session.getRequest();
        double reachSq = (request.getAttackReach() - 0.1) * (request.getAttackReach() - 0.1);
        float yaw = initialYaw;
        int predictionIndex = basePredictionIndex;

        for (int step = 0; step < 10; step++) {
            sim.setFactor(yaw);
            WalkPathExecutor.Controls controls = candidate.inputAtTick(step);
            controls.applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
            result.setSimulatedTicks(result.getSimulatedTicks() + 1);

            String violation = checkSafetyViolation(planner, session, sim);
            result.setRejectionReason(violation);
            if (violation != null) {
                return false;
            }

            Vec3 targetPos = session.getPredictedTargetPositions().get(++predictionIndex);
            recordStepMetrics(session, request, sim, controls, targetPos, reachSq, step, result);
            yaw = stepYawTowardTarget(yaw, sim, targetPos.add(0.0, (double) entity.getBbHeight() / 2.0, 0.0));
        }
        return true;
    }

    private static void recordStepMetrics(
        SearchSession session,
        MeleeMovementPlanner.PlanRequest request,
        PlayerPhysicsSimulator sim,
        WalkPathExecutor.Controls controls,
        Vec3 targetPos,
        double reachSq,
        int step,
        SimulationResult result
    ) {
        AABB hitbox = request.getTarget().getHitboxAt(targetPos);
        Vec3 eyePos = eyePositionOf(sim);
        if (sim.isPrimaryEnabled()) {
            result.setWallCollisionTicks(result.getWallCollisionTicks() + 1);
        }
        if (session.passedThroughTarget(sim.getPosition(), targetPos)) {
            result.setPassedThroughTarget(true);
        }
        if (controls.getForward() != 0 || controls.getStrafe() != 0) {
            result.setActiveInputTicks(result.getActiveInputTicks() + 1);
        }

        double surfaceDist = WorldUtils.horizontalDistance(sim.getPosition(), targetPos) - session.getTargetRadiusOffset();
        result.getSurfaceDistances()[step] = surfaceDist;
        result.getGoalErrors()[step] = computeGoalError(session, sim.getPosition(), surfaceDist);

        if (hitbox.distanceToSqr(eyePos) > reachSq) {
            result.setOutOfReachTicks(result.getOutOfReachTicks() + 1);
        }
        if ((step == 4 || step == 9) && !hasLineOfSight(request, eyePos, hitbox)) {
            result.setOccludedChecks(result.getOccludedChecks() + 1);
        }
    }

    private static void settleAirborneTail(
        MeleeMovementPlanner planner,
        SearchSession session,
        Candidate candidate,
        PlayerPhysicsSimulator sim,
        SimulationResult result
    ) {
        int airTicks = 0;
        while (!sim.isEnabled() && !sim.isStatePrimary() && airTicks < 30) {
            new WalkPathExecutor.Controls(candidate.isSneak()).applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
            result.setSimulatedTicks(result.getSimulatedTicks() + 1);
            airTicks++;
            String violation = checkSafetyViolation(planner, session, sim);
            result.setRejectionReason(violation);
            if (violation != null) {
                return;
            }
        }
        if (!sim.isEnabled() && !sim.isStatePrimary()) {
            result.setRejectionReason("no landing");
            return;
        }
        result.setFinalPose(sim);
    }

    public static boolean certifyCandidate(
        MeleeMovementPlanner planner,
        SearchSession session,
        SimulationResult simulationResult,
        List<Float> yawPerturbations
    ) {
        PlayerPhysicsSimulator sim = simulationResult.getFinalPose().getPositionPrimary();
        for (int i = 0; i < 6; i++) {
            new WalkPathExecutor.Controls(simulationResult.getCandidate().isSneak()).applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
            session.setSimulatedTickCount(session.getSimulatedTickCount() + 1);
            if (checkSafetyViolation(planner, session, sim) != null) {
                return false;
            }
        }
        if (session.passedThroughTarget(sim.getPosition(), CollectionsKt.last(session.getPredictedTargetPositions()))) {
            return false;
        }
        for (float perturbation : yawPerturbations) {
            SimulationResult perturbed = simulateCandidate(planner, session, simulationResult.getCandidate(), perturbation);
            session.setSimulatedTickCount(session.getSimulatedTickCount() + perturbed.getSimulatedTicks());
            if (perturbed.getRejectionReason() != null) {
                return false;
            }
        }
        return true;
    }

    public static double scoreSimulation(
        MeleeMovementPlanner planner,
        SearchSession session,
        SimulationResult result
    ) {
        MeleeMovementPlanner.PlanRequest request = session.getRequest();
        Candidate candidate = result.getCandidate();
        boolean waypointMode = request.getWaypointOverride() != null && !request.isSpacingOnly();

        double discount = 1.0;
        double weightSum = 0.0;
        double weightedCost = 0.0;
        for (int i = 0; i < 10; i++) {
            weightedCost += discount * evaluateTickCost(
                request,
                result.getSurfaceDistances()[i],
                result.getGoalErrors()[i],
                waypointMode
            );
            weightSum += discount;
            discount *= 0.95;
        }
        weightedCost += 6.0 * evaluateTickCost(request, result.getSurfaceDistances()[9], result.getGoalErrors()[9], waypointMode);
        weightSum += 6.0;

        double score = weightedCost / weightSum;
        return applyCandidatePenalties(planner, session, request, candidate, result, waypointMode, score);
    }

    private static double applyCandidatePenalties(
        MeleeMovementPlanner planner, SearchSession session, MeleeMovementPlanner.PlanRequest request,
        Candidate candidate, SimulationResult result, boolean waypointMode, double baseScore
    ) {
        double score = baseScore + computeMotionAndReachPenalties(session, request, candidate, result, waypointMode);
        MeleeMovementPlanner.StepDirection stepBias = session.getStepBias();
        boolean matchesBias = stepBias != null && matchesStepBias(candidate, stepBias);
        if (!matchesBias) {
            score += request.getInputPenaltyWeight() * (double) result.getActiveInputTicks() / 10.0;
        }
        if (!Objects.equals(candidate, planner.lastSelectedCandidate)) {
            score += 0.4;
        }
        if (isRecentStrafeFlip(planner, session, candidate)) {
            score += 1.0;
        }
        if (session.isNeedsBrake() && candidate.isSneak() && !request.isForceSneak()) {
            score -= 0.5;
        }
        if (session.isHoldSneak() && !candidate.isSneak() && candidate.isMoving()) {
            score += 0.3;
        }
        return matchesBias ? score - 0.6 : score;
    }

    private static double computeMotionAndReachPenalties(
        SearchSession session, MeleeMovementPlanner.PlanRequest request,
        Candidate candidate, SimulationResult result, boolean waypointMode
    ) {
        MeleeMovementPlanner.DistanceBand band = request.getDistanceBand();
        double penalty = 0.6 * (double) result.getWallCollisionTicks() / 10.0 + 0.4 * (double) result.getOccludedChecks();
        boolean outsideBand = session.getInitialSurfaceDistance() < band.getMinDistance()
            || session.getInitialSurfaceDistance() > band.getMaxDistance();
        if (!candidate.isMoving() && !waypointMode && outsideBand) {
            penalty += 0.3;
        }
        if (result.isPassedThroughTarget()) {
            penalty += 6.0;
        }
        if (!waypointMode) {
            penalty += 2.0 * (double) result.getOutOfReachTicks() / 10.0;
        }
        if (candidate.isMoving() && hasInsufficientDisplacement(session, result)) {
            penalty += 0.6;
        }
        return penalty;
    }

    private static boolean isRecentStrafeFlip(MeleeMovementPlanner planner, SearchSession session, Candidate candidate) {
        return candidate.getStrafe() != 0
            && planner.lastStrafeDirection != 0
            && candidate.getStrafe() != planner.lastStrafeDirection
            && session.getStartTick() - planner.lastStrafeFlipTick < 20L;
    }

    public static double evaluateTickCost(
        MeleeMovementPlanner.PlanRequest request,
        double surfaceDist,
        double goalError,
        boolean waypointMode
    ) {
        MeleeMovementPlanner.DistanceBand band = request.getDistanceBand();
        double cost = 0.0;
        if (waypointMode) {
            cost += 0.5 * goalError * goalError;
        } else {
            if (surfaceDist < band.getMinDistance()) {
                double diff = band.getMinDistance() - surfaceDist;
                cost += 4.0 * diff * diff;
            } else if (surfaceDist > band.getMaxDistance()) {
                double diff = surfaceDist - band.getMaxDistance();
                cost += diff * diff;
            }
            cost += request.getGoalErrorWeight() * goalError * goalError;
        }

        if (surfaceDist < band.getHardMinDistance()) {
            double hardDiff = band.getHardMinDistance() - surfaceDist;
            cost += 8.0 * hardDiff * hardDiff;
        }
        return cost;
    }

    private static boolean hasInsufficientDisplacement(SearchSession session, SimulationResult result) {
        Candidate candidate = result.getCandidate();
        double horizDist = WorldUtils.horizontalDistance(result.getFinalPose().getPosition(), session.getStartPose().getPosition());
        double speedFactor;
        if (candidate.isSneak()) {
            speedFactor = session.getStartPose().getDistancePrimary();
        } else {
            speedFactor = candidate.isSprint() ? 1.3 : 1.0;
        }
        int activeTicks = candidate.getPulse() > 0 ? candidate.getPulse() : 10;
        return horizDist < 0.18 * session.getStartPose().getDistance() * 2.16 * speedFactor * (double) activeTicks;
    }

    private static boolean matchesStepBias(Candidate candidate, MeleeMovementPlanner.StepDirection stepDirection) {
        if (candidate.getPulse() <= 0 || candidate.isSprint()) {
            return false;
        }
        return switch (stepDirection) {
            case BACK -> candidate.getForward() < 0 && candidate.getStrafe() == 0;
            case LEFT -> candidate.getStrafe() > 0 && candidate.getForward() == 0;
            case RIGHT -> candidate.getStrafe() < 0 && candidate.getForward() == 0;
        };
    }

    public static boolean shouldBrakeBeforeTarget(
        MeleeMovementPlanner planner,
        MeleeMovementPlanner.PlanRequest request,
        PlayerPhysicsSimulator startPose,
        List<WalkPathExecutor.Controls> committedInputs,
        List<Vec3> predictedPositions
    ) {
        PlayerPhysicsSimulator sim = startPose.getPositionPrimary();
        for (WalkPathExecutor.Controls controls : committedInputs) {
            controls.applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
        }
        for (int i = 0; i < 8; i++) {
            new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null).applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
        }

        double radiusOffset = Math.max(0.0, (double) request.getTarget().getEntity().getBbWidth() / 2.0 - 0.3);
        double initialSep = WorldUtils.horizontalDistance(startPose.getPosition(), predictedPositions.get(0)) - radiusOffset;
        double coastSep = new TargetAxisFrame(startPose.getPosition(), predictedPositions.get(0))
            .signedSeparation(sim.getPosition(), predictedPositions.get(10)) - radiusOffset;
        double minStopDist = request.getDistanceBand().getMinDistance() > 0.0
            ? request.getDistanceBand().getMinDistance()
            : request.getDistanceBand().getIdealDistance() - 0.3;

        boolean needsBrake = coastSep < minStopDist && coastSep < initialSep - 0.3;
        if (needsBrake && !planner.brakeLogged) {
            String sneakNote = request.isAllowBrakeSneak() ? "" : ", no sneak";
            NebulaChatLogger.logText(
                "Melee Combat",
                "Brake: a coast from " + NebulaRuntime.computeDistance(initialSep, 1)
                    + " stops " + NebulaRuntime.computeDistance(coastSep, 1)
                    + " from the target, under " + NebulaRuntime.computeDistance(minStopDist, 1)
                    + sneakNote
            );
        }
        planner.brakeLogged = needsBrake;
        return needsBrake;
    }

    public static boolean wouldOvershootTarget(
        MeleeMovementPlanner.PlanRequest request,
        PlayerPhysicsSimulator startPose,
        Candidate candidate
    ) {
        PlayerPhysicsSimulator sim = startPose.getPositionPrimary();
        int totalTicks = candidate.getPulse() + 8;
        for (int i = 0; i < totalTicks; i++) {
            candidate.inputAtTick(i).applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
        }
        double radiusOffset = Math.max(0.0, (double) request.getTarget().getEntity().getBbWidth() / 2.0 - 0.3);
        Vec3 targetPos = request.getTarget().getPosition();
        double finalSep = new TargetAxisFrame(startPose.getPosition(), targetPos).signedSeparation(sim.getPosition(), targetPos) - radiusOffset;
        return finalSep < request.getDistanceBand().getIdealDistance() - 0.3;
    }

    public static boolean detectForwardBlockage(SearchSession session) {
        MeleeMovementPlanner.PlanRequest request = session.getRequest();
        if (request.isSpacingOnly()
            || request.getWaypointOverride() != null
            || session.getInitialSurfaceDistance() <= request.getDistanceBand().getMaxDistance()) {
            return false;
        }

        List<SimulationResult> forwardSimulations = new ArrayList<>();
        for (ScoredCandidate scored : session.getScoredCandidates()) {
            if (scored.getSimulation().getCandidate().getForward() > 0) {
                forwardSimulations.add(scored.getSimulation());
            }
        }
        if (forwardSimulations.isEmpty()) {
            return false;
        }

        for (SimulationResult sim : forwardSimulations) {
            double forwardProgress = session.getTargetAxis().projectDelta(
                session.getStartPose().getPosition(),
                sim.getFinalPose().getPosition()
            );
            if (sim.getWallCollisionTicks() <= 0 || forwardProgress >= 0.3) {
                return false;
            }
        }
        return true;
    }

    public static void logPlanSummary(MeleeMovementPlanner planner, SearchSession session, Candidate chosen) {
        ScoredCandidate certified = session.getCertifiedCandidate();
        String status;
        if (certified != null) {
            status = "CERTIFIED";
        } else {
            status = !session.getScoredCandidates().isEmpty() ? "UNSAFE" : "NO SAFE ACTION";
        }

        String summaryKey = chosen.getLabel() + " " + status;
        if (Objects.equals(summaryKey, planner.lastLoggedPlanSummary)) {
            return;
        }
        planner.lastLoggedPlanSummary = summaryKey;

        String endDistPart = formatCertifiedOutcome(certified);
        String rejectionPart = formatRejectionBreakdown(session);
        MeleeMovementPlanner.StepDirection bias = session.getStepBias();
        String biasPart = bias != null ? ", step " + bias.name().toLowerCase(Locale.ROOT) : "";

        MeleeMovementPlanner.DistanceBand band = session.getRequest().getDistanceBand();
        double dy = NebulaRuntime.computeDistance(
            session.getPredictedTargetPositions().get(0).y - session.getStartPose().getDistanceAlternate(),
            1
        );
        double speed = NebulaRuntime.computeDistance(session.getStartPose().getSecondaryPosition().horizontalDistance(), 2);
        String bandInfo = "band " + NebulaRuntime.computeDistance(band.getMinDistance(), 1)
            + "-" + NebulaRuntime.computeDistance(band.getMaxDistance(), 1)
            + ", dy " + dy + ", v " + speed;

        double startDist = NebulaRuntime.computeDistance(session.getInitialSurfaceDistance(), 1);
        double scoreVal = NebulaRuntime.computeDistance(certified != null ? certified.getScore() : Double.NaN, 2);
        long ticksSpent = planner.currentTick - session.getStartTick() + 1L;
        double elapsedMs = NebulaRuntime.computeDistance((double) session.getElapsedNanos() / 1_000_000.0, 1);

        NebulaChatLogger.logText(
            "Melee Combat",
            "Plan " + chosen.getLabel() + " " + status + " d " + startDist + endDistPart
                + " score " + scoreVal
                + ", " + session.getScoredCandidates().size() + " ok, "
                + session.getRejectedSimulations().size() + " rejected" + rejectionPart
                + ", " + bandInfo
                + ", " + session.getSimulatedTickCount() + " sims over " + ticksSpent + "t, "
                + elapsedMs + " ms" + biasPart
        );
    }

    private static String formatCertifiedOutcome(ScoredCandidate certified) {
        if (certified == null || certified.getSimulation() == null) {
            return "";
        }
        SimulationResult sim = certified.getSimulation();
        double finalDist = NebulaRuntime.computeDistance(sim.getSurfaceDistances()[9], 1);
        String throughSuffix = sim.isPassedThroughTarget() ? " THROUGH" : "";
        return " -> " + finalDist + throughSuffix;
    }

    private static String formatRejectionBreakdown(SearchSession session) {
        String joined = KotlinStringUtils.joinToString(
            GroupingKt.eachCount(new RejectionReasonGrouping(session.getRejectedSimulations())).entrySet(),
            ", ",
            entry -> MeleeMovementPlanner.formatRejectionCount((Map.Entry) entry)
        );
        return joined.isEmpty() ? "" : " (" + joined + ")";
    }

    private static double computeGoalError(SearchSession session, Vec3 pos, double surfaceDist) {
        MeleeMovementPlanner.PlanRequest request = session.getRequest();
        Vec3 waypoint = request.getWaypointOverride();
        if (waypoint != null && !request.isSpacingOnly()) {
            return WorldUtils.horizontalDistance(pos, waypoint);
        }
        return surfaceDist - request.getDistanceBand().getIdealDistance();
    }

    private static boolean hasLineOfSight(MeleeMovementPlanner.PlanRequest request, Vec3 eyePos, AABB hitbox) {
        LivingEntity entity = request.getTarget().getEntity();
        Vec3 center = hitbox.getCenter();
        return AimPointSampler.canReachAimPointDefault(eyePos, hitbox, center, 30.0, entity, request.getLineOfSightFilter(), null, 64, null)
            || AimPointSampler.canReachAimPointDefault(
                eyePos,
                hitbox,
                new Vec3(center.x, hitbox.maxY - 0.1, center.z),
                30.0,
                entity,
                request.getLineOfSightFilter(),
                null,
                64,
                null
            );
    }

    public static Vec3 eyePositionOf(PlayerPhysicsSimulator sim) {
        return sim.getPosition().add(0.0, sim.getFactor(), 0.0);
    }

    private static float stepYawTowardTarget(float currentYaw, PlayerPhysicsSimulator sim, Vec3 targetPoint) {
        float targetYaw = Rotation.COMPANION.resolveRotationSecondary(targetPoint, eyePositionOf(sim)).getYaw();
        float delta = RangesKt.coerceIn(Mth.wrapDegrees(targetYaw - currentYaw) * MeleeMovementPlanner.YAW_SMOOTH_ALPHA, -30.0F, 30.0F);
        return currentYaw + delta;
    }
}
