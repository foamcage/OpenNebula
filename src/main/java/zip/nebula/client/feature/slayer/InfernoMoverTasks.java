package zip.nebula.client.feature.slayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.feature.slayer.hud.PowerOrbAreaTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.MovePlan;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.MovePriority;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.SpotGoal;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.TapBatch;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.TapCandidate;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.TapGuard;
import zip.nebula.client.feature.slayer.inferno.InfernoMovementSimulator;
import zip.nebula.client.feature.slayer.inferno.InfernoPlanExecutor;
import zip.nebula.client.feature.slayer.inferno.InfernoTapPlanner;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

final class InfernoMoverTasks {

    private InfernoMoverTasks() {
    }

    static WalkPathExecutor.Controls tickAndComputeInput(InfernoMover self) {
        updateTickTelemetry(self);
        if (self.isAirborneOutsideLiquid()) {
            MovePlan plan = InfernoMover.activePlan;
            if (plan != null && (plan.getPriority() == MovePriority.HOP || plan.getTimedInput() != null)) {
                return InfernoPlanExecutor.stepActivePlan(self);
            }
            return InfernoMover.lastOutputInput;
        }
        MovePlan currentPlan = InfernoMover.activePlan;
        for (MovePriority priority : MovePriority.getEntries()) {
            if (currentPlan != null && priority.compareTo(currentPlan.getPriority()) >= 0) {
                break;
            }
            boolean pitAllowed = priority != MovePriority.PIT || currentPlan == null || self.isPitImminent();
            if (pitAllowed
                && self.isModeOffCooldown(priority)
                && self.shouldTriggerPriority(priority)
                && self.executePriorityPlanner(priority)) {
                break;
            }
        }
        if (InfernoMover.activePlan == null && shouldJumpAttackAirborne(self)) {
            InfernoMover.lastOutputInput = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
            return InfernoMover.INPUT_JUMP;
        }
        return InfernoPlanExecutor.stepActivePlan(self);
    }

    static void updateTickTelemetry(InfernoMover self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player.onGround() && !player.isInLava()) {
            InfernoMover.lastGroundedY = player.getY();
        }
        InfernoMover.cameraTurnSpeed = Float.isNaN(InfernoMover.prevPlayerYaw)
            ? 0.0
            : Math.hypot(
                Mth.wrapDegrees(player.getYRot() - InfernoMover.prevPlayerYaw),
                player.getXRot() - InfernoMover.prevPlayerPitch
            );
        InfernoMover.prevPlayerYaw = player.getYRot();
        InfernoMover.prevPlayerPitch = player.getXRot();

        LivingEntity focus = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
        updateFocusTracking(player, focus);
        updateBeamAndDemonTimers(self, player);
        updateTargetReachAndHover(self, player, focus);
    }

    private static void updateFocusTracking(LocalPlayer player, LivingEntity focus) {
        int focusId = focus != null ? focus.getId() : -1;
        if (focusId != InfernoMover.trackedFocusEntityId) {
            InfernoMover.trackedFocusEntityId = focusId;
            InfernoMover.focusChangedTick = InfernoBossController.INSTANCE.getTimestamp();
            InfernoMover.firstFacedFocusTick = -1L;
            MovePlan plan = InfernoMover.activePlan;
            if (plan != null && (plan.getPriority() == MovePriority.REACH || plan.getPriority() == MovePriority.BACK)) {
                InfernoMover.INSTANCE.endPlan(plan, "focus changed");
            }
            InfernoMover.lastFailureLogs.remove(MovePriority.REACH);
            InfernoMover.modeCooldowns.remove(MovePriority.REACH);
            InfernoMover.reachStalledSinceTick = -1L;
            InfernoMover.outOfReachTicks = 0;
            InfernoMover.softReachTicks = 0;
            InfernoMover.airborneTargetTicks = 0;
            InfernoMover.tooCloseTicks = 0;
            InfernoMover.recentFocusDistances.clear();
        }
        if (focus != null) {
            InfernoMover.recentFocusDistances.addLast(
                WorldUtils.horizontalDistance(player.position(), focus.getRootVehicle().position())
            );
        }
        if (InfernoMover.recentFocusDistances.size() > 6) {
            InfernoMover.recentFocusDistances.removeFirst();
        }
    }

    private static void updateBeamAndDemonTimers(InfernoMover self, LocalPlayer player) {
        if (InfernoMover.tankingCurrentBeam
            && InfernoMover.activePlan == null
            && self.ticksUntilBeamHit(player.getBoundingBox(), 8, true) > 8) {
            InfernoMover.tankingCurrentBeam = false;
        }
        if (InfernoSlayerFeature.INSTANCE.getEntry() != null && InfernoMover.activePlan != null) {
            MovePlan plan = InfernoMover.activePlan;
            if (!plan.getPriority().isUrgent()) {
                InfernoMover.INSTANCE.endPlan(plan, "our pillar is up");
            }
        }
        if (InfernoBossController.INSTANCE.getSecondaryEntries() != InfernoMover.lastDemonPositions) {
            InfernoMover.lastDemonPositions = InfernoBossController.INSTANCE.getSecondaryEntries();
            InfernoMover.spotReadyTick = -1L;
            InfernoMover.cachedSpotGoalTick = -1L;
            InfernoMover.lastFailureLogs.remove(MovePriority.SPOT);
        }
        if (InfernoMover.spotReadyTick < 0L
            && !InfernoBossController.INSTANCE.getSecondaryEntries().isEmpty()
            && !InfernoBossController.INSTANCE.getEntries().isEmpty()) {
            InfernoMover.spotReadyTick = InfernoBossController.INSTANCE.getTimestamp()
                + RangesKt.random(InfernoMover.DEMON_REACTION_TICKS, Random.Default);
        }
    }

    private static void updateTargetReachAndHover(InfernoMover self, LocalPlayer player, LivingEntity rawFocus) {
        LivingEntity target = (rawFocus != null && rawFocus.getVehicle() == null) ? rawFocus : null;
        if (InfernoMover.firstFacedFocusTick < 0L && target != null && self.isFacingEntity(target)) {
            InfernoMover.firstFacedFocusTick = InfernoBossController.INSTANCE.getTimestamp();
        }
        boolean inReach = target != null && self.isTargetInReachFromPlayer(target);
        InfernoMover.outOfReachTicks = (target != null && !inReach) ? InfernoMover.outOfReachTicks + 1 : 0;
        InfernoMover.softReachTicks = (target != null && inReach && !self.canHitInIdealRange(target) && !self.isFocusApproaching())
            ? InfernoMover.softReachTicks + 1
            : 0;
        if (target == null || inReach) {
            InfernoMover.reachStalledSinceTick = -1L;
        }
        double heightAboveFloor = computeHeightAboveFloor(target);
        InfernoMover.targetHeightAboveFloor = heightAboveFloor;
        boolean tooClose = target != null
            && heightAboveFloor <= 1.0
            && WorldUtils.horizontalDistance(player.position(), target.position()) < 1.4;
        InfernoMover.tooCloseTicks = tooClose ? InfernoMover.tooCloseTicks + 1 : 0;
        InfernoMover.airborneTargetTicks = heightAboveFloor > 1.0 ? InfernoMover.airborneTargetTicks + 1 : 0;
        int airTicks = InfernoMover.airborneTargetTicks;
        InfernoMover.targetHoverOffset = (airTicks >= 1 && airTicks < 16) ? heightAboveFloor : 0.0;
    }

    private static double computeHeightAboveFloor(LivingEntity target) {
        if (target == null) {
            return 0.0;
        }
        Double floorY = InfernoMovementSimulator.INSTANCE.findStandableFloorY(
            target.getX(), target.getZ(), target.getY(), 8.0
        );
        return floorY != null ? target.getY() - floorY : 0.0;
    }

    static boolean planReachMove(InfernoMover self) {
        LivingEntity focus = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
        if (focus == null || !self.isFacingEntity(focus) || InfernoMover.cameraTurnSpeed >= 6.0) {
            return false;
        }
        double targetRange = (!self.isTargetInReachFromPlayer(focus) && self.isFocusApproaching()) ? 4.5 : 3.0;
        double minSpacing = focus == InfernoBossController.INSTANCE.getEntries().get(InfernoBossController.QuaziiKind.QUAZII) ? 2.5 : 1.5;
        Function0<AABB> adjustedBox = () -> focus.getBoundingBox().move(0.0, -InfernoMover.targetHoverOffset, 0.0);
        Function1<Vec3, Double> eyeDist = vec -> Math.sqrt(adjustedBox.invoke().distanceToSqr(vec.add(0.0, 1.62, 0.0)));
        double currentDist = eyeDist.invoke(MinecraftAccessor.getPlayer().position());
        if (InfernoMover.targetHoverOffset > 0.0
            && currentDist <= targetRange
            && self.hasMeleeSightToBox(MinecraftAccessor.getPlayer().getEyePosition(), adjustedBox.invoke())) {
            return false;
        }
        return executeReachCandidates(self, focus, targetRange, minSpacing, currentDist, adjustedBox, eyeDist);
    }

    private static boolean executeReachCandidates(
        InfernoMover self,
        LivingEntity focus,
        double targetRange,
        double minSpacing,
        double currentDist,
        Function0<AABB> adjustedBox,
        Function1<Vec3, Double> eyeDist
    ) {
        Function1<Vec3, Boolean> spacingOk = vec -> WorldUtils.horizontalDistance(vec, focus.getRootVehicle().position()) >= minSpacing;
        Function1<Vec3, Boolean> idealGoal = vec -> Boolean.TRUE.equals(spacingOk.invoke(vec))
            && eyeDist.invoke(vec) <= targetRange
            && self.hasMeleeSightToBox(vec.add(0.0, 1.62, 0.0), adjustedBox.invoke());
        Function1<TapCandidate, String> logFormatter = candidate -> formatReachLog(self, eyeDist, focus, candidate);
        Function1<TapCandidate, TapGuard> guardFactory = candidate -> new TapGuard(
            idealGoal,
            spacingOk,
            () -> candidate.getTimedInput().getInput().getStrafe() == 0 && self.isFacingEntity(focus)
        );

        TapBatch forwardBatch = InfernoTapPlanner.evaluateTapBatch(
            self, MovePriority.REACH, InfernoTapPlanner.buildTimedInputs(self.getForwardTapInputs(), InfernoMover.REACH_TAP_TICKS, false)
        );
        TapCandidate ideal = InfernoMover.selectBestCandidateDefault(
            self, forwardBatch, candidate -> idealGoal.invoke(candidate.getEndPosition()), null, null, 6, null
        );
        if (ideal != null) {
            return self.commitTapPlan(MovePriority.REACH, ideal, logFormatter.invoke(ideal), guardFactory.invoke(ideal));
        }
        if (self.isTargetAirborneLong() && WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), focus.position()) <= 3.0) {
            return planSneakUnderAirborne(self, focus, targetRange);
        }
        TapCandidate around = InfernoTapPlanner.planAroundObstacle(
            self,
            idealGoal,
            spacingOk,
            () -> InfernoTapPlanner.mergeTapBatches(
                forwardBatch,
                InfernoTapPlanner.evaluateTapBatch(
                    self,
                    MovePriority.REACH,
                    InfernoTapPlanner.buildTimedInputs(InfernoMover.LATERAL_AND_BACK_INPUTS, InfernoMover.REACH_TAP_TICKS, false)
                )
            )
        );
        if (around != null) {
            return self.commitTapPlan(MovePriority.REACH, around, "around, " + logFormatter.invoke(around), guardFactory.invoke(around));
        }
        return commitCloserReachFallback(self, forwardBatch, spacingOk, eyeDist, currentDist, logFormatter, guardFactory);
    }

    private static boolean commitCloserReachFallback(
        InfernoMover self,
        TapBatch forwardBatch,
        Function1<Vec3, Boolean> spacingOk,
        Function1<Vec3, Double> eyeDist,
        double currentDist,
        Function1<TapCandidate, String> logFormatter,
        Function1<TapCandidate, TapGuard> guardFactory
    ) {
        Function1<TapCandidate, Boolean> isCloser = candidate -> Boolean.TRUE.equals(spacingOk.invoke(candidate.getEndPosition()))
            && eyeDist.invoke(candidate.getEndPosition()) < currentDist - 0.5;
        TapCandidate closer = InfernoMover.selectBestCandidateDefault(
            self,
            forwardBatch,
            candidate -> candidate.getTimedInput().getInput().getStrafe() == 0 && Boolean.TRUE.equals(isCloser.invoke(candidate)),
            null,
            candidate -> eyeDist.invoke(candidate.getEndPosition()),
            2,
            null
        );
        if (closer == null) {
            closer = InfernoMover.selectBestCandidateDefault(
                self, forwardBatch, isCloser, null, candidate -> eyeDist.invoke(candidate.getEndPosition()), 2, null
            );
            if (closer == null) {
                return self.recordTapFailure(MovePriority.REACH, forwardBatch);
            }
        }
        long stalledTick = InfernoMover.reachStalledSinceTick >= 0L
            ? InfernoMover.reachStalledSinceTick
            : InfernoBossController.INSTANCE.getTimestamp();
        self.commitTapPlan(MovePriority.REACH, closer, "closer, " + logFormatter.invoke(closer), guardFactory.invoke(closer));
        if (!self.isTargetAirborneLong()) {
            InfernoMover.reachStalledSinceTick = stalledTick;
        }
        return true;
    }

    private static String formatReachLog(
        InfernoMover self,
        Function1<Vec3, Double> eyeDist,
        LivingEntity target,
        TapCandidate candidate
    ) {
        double dist = NebulaRuntime.computeDistance(eyeDist.invoke(candidate.getEndPosition()), 1);
        String hoverNote = InfernoMover.targetHoverOffset > 0.0
            ? ", met " + NebulaRuntime.computeDistance(InfernoMover.targetHoverOffset, 1) + " lower"
            : "";
        return dist + " from #" + target.getId() + hoverNote + ", " + self.formatTargetTelemetry(target);
    }

    static boolean planSneakUnderAirborne(InfernoMover self, LivingEntity target, double reachLimit) {
        Function1<Vec3, Double> horizDist = vec -> WorldUtils.horizontalDistance(vec, target.position());
        Function1<Vec3, Boolean> inReachAndSight = vec -> {
            Vec3 eyePos = vec.add(0.0, 1.62, 0.0);
            return self.distanceToEntityBox(target, eyePos) <= reachLimit && self.hasLineOfSightToEntity(eyePos, target);
        };
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        if (Boolean.TRUE.equals(inReachAndSight.invoke(playerPos))) {
            return false;
        }
        double currentHoriz = horizDist.invoke(playerPos);
        TapBatch batch = InfernoTapPlanner.evaluateTapBatch(
            self,
            MovePriority.REACH,
            InfernoTapPlanner.buildTimedInputs(InfernoMover.SNEAK_APPROACH_INPUTS, InfernoMover.REACH_TAP_TICKS, false)
        );
        TapCandidate best = InfernoMover.selectBestCandidateDefault(
            self, batch, candidate -> inReachAndSight.invoke(candidate.getEndPosition()), null, null, 6, null
        );
        if (best == null) {
            best = InfernoMover.selectBestCandidateDefault(
                self,
                batch,
                candidate -> horizDist.invoke(candidate.getEndPosition()) < currentHoriz - 0.15,
                null,
                candidate -> horizDist.invoke(candidate.getEndPosition()),
                2,
                null
            );
        }
        if (best == null) {
            InfernoMover.modeCooldowns.put(MovePriority.REACH, InfernoBossController.INSTANCE.getTimestamp() + 4L);
            return false;
        }
        double endDist = NebulaRuntime.computeDistance(self.distanceToEntityBox(target, best.getEndPosition().add(0.0, 1.62, 0.0)), 1);
        String desc = "under, " + endDist + " from #" + target.getId() + ", " + self.formatTargetTelemetry(target);
        TapGuard guard = new TapGuard(inReachAndSight, vec -> true, () -> false);
        return self.commitTapPlan(MovePriority.REACH, best, desc, guard);
    }

    static boolean planBackoffMove(InfernoMover self) {
        LivingEntity threat = InfernoPlanExecutor.findTooCloseEntity(InfernoMover.tooCloseTicks);
        if (threat == null) {
            return false;
        }
        boolean isBeamQuazii = threat == InfernoBossController.INSTANCE.getEntries().get(InfernoBossController.QuaziiKind.QUAZII)
            && InfernoSlayerFeature.INSTANCE.getDodgeBeam();
        double idealSpacing = isBeamQuazii ? 2.6 : 2.2;
        double minSpacing = isBeamQuazii ? 1.6 : 1.4;
        Function1<Vec3, Double> distFn = vec -> WorldUtils.horizontalDistance(vec, threat.position());

        List<WalkPathExecutor.Controls> controls = selectBackoffInputs(isBeamQuazii);
        TapBatch batch = InfernoTapPlanner.evaluateTapBatch(
            self, MovePriority.BACK, InfernoTapPlanner.buildTimedInputs(controls, InfernoMover.DODGE_TAP_TICKS, false)
        );
        TapCandidate best = InfernoTapPlanner.selectBestCandidate(
            batch,
            candidate -> distFn.invoke(candidate.getEndPosition()) >= idealSpacing,
            self::keepsTarget,
            self::outsideOrbDistance
        );
        if (best == null) {
            best = InfernoMover.selectBestCandidateDefault(
                self,
                batch,
                candidate -> distFn.invoke(candidate.getEndPosition()) >= minSpacing,
                null,
                candidate -> -distFn.invoke(candidate.getEndPosition()),
                2,
                null
            );
            if (best == null) {
                return self.recordTapFailure(MovePriority.BACK, batch);
            }
        }
        double finalDist = NebulaRuntime.computeDistance(distFn.invoke(best.getEndPosition()), 1);
        return self.commitTapPlan(MovePriority.BACK, best, finalDist + " from #" + threat.getId(), null);
    }

    private static List<WalkPathExecutor.Controls> selectBackoffInputs(boolean isBeamQuazii) {
        if (PowerOrbAreaTracker.INSTANCE.resolveDistance(MinecraftAccessor.getPlayer().position()) > 0.0) {
            return InfernoMover.RETREAT_INPUTS;
        }
        if (isBeamQuazii) {
            return CollectionsKt.listOf(InfernoMover.INPUT_BACK, InfernoMover.INPUT_LEFT, InfernoMover.INPUT_RIGHT);
        }
        return CollectionsKt.listOf(InfernoMover.INPUT_BACK);
    }

    static boolean planSpotPositioning(InfernoMover self) {
        if (InfernoMover.cameraTurnSpeed >= 6.0) {
            return false;
        }
        SpotGoal spotGoal = self.getCachedSpotGoal();
        if (spotGoal == null) {
            return false;
        }
        double currentErr = spotGoal.getErrorDistance().invoke(MinecraftAccessor.getPlayer().position());
        List<WalkPathExecutor.Controls> controls = CollectionsKt.plus(self.getForwardTapInputs(), InfernoMover.LATERAL_AND_BACK_INPUTS);
        TapBatch batch = InfernoTapPlanner.evaluateTapBatch(
            self, MovePriority.SPOT, InfernoTapPlanner.buildTimedInputs(controls, InfernoMover.REACH_TAP_TICKS, false)
        );
        TapCandidate direct = InfernoMover.selectBestCandidateDefault(
            self, batch, candidate -> spotGoal.holds(candidate.getEndPosition()), self::outsideOrbDistance, null, 4, null
        );
        if (direct != null) {
            return self.commitTapPlan(MovePriority.SPOT, direct, spotGoal.getLabel(), null);
        }
        TapCandidate around = InfernoTapPlanner.planAroundObstacle(
            self, spotGoal::holds, spotGoal.getSafetyPredicate(), () -> batch
        );
        if (around != null) {
            return self.commitTapPlan(MovePriority.SPOT, around, "around, " + spotGoal.getLabel(), null);
        }
        TapCandidate closer = InfernoMover.selectBestCandidateDefault(
            self,
            batch,
            candidate -> Boolean.TRUE.equals(spotGoal.getSafetyPredicate().invoke(candidate.getEndPosition()))
                && spotGoal.getErrorDistance().invoke(candidate.getEndPosition()) < currentErr - 0.3,
            null,
            candidate -> spotGoal.getErrorDistance().invoke(candidate.getEndPosition()),
            2,
            null
        );
        if (closer == null) {
            return self.recordTapFailure(MovePriority.SPOT, batch);
        }
        return self.commitTapPlan(MovePriority.SPOT, closer, spotGoal.getLabel(), null);
    }

    static Vec3 findSafeMeleeStandSpot(InfernoMover self, LivingEntity target) {
        if (!self.isEntityInHazard(target)) {
            return target.position();
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double timestamp = (double) InfernoBossController.INSTANCE.getTimestamp();
        List<Vec3> gridSpots = collectNearbyFloorSpots(target);
        gridSpots.sort(Comparator.comparingDouble(spot -> spot.distanceToSqr(player.position())));

        for (Vec3 spot : gridSpots) {
            AABB bounds = player.getBoundingBox().move(spot.subtract(player.position()));
            Vec3 eyePos = spot.add(0.0, 1.62, 0.0);
            if (!InfernoHazardTracker.invokeWithDefaults(InfernoHazardTracker.INSTANCE, bounds, bounds, timestamp, timestamp + 100.0, null, 16, null)
                && self.distanceToEntityBox(target, eyePos) <= 3.0
                && self.hasLineOfSightToEntity(eyePos, target)) {
                return spot;
            }
        }
        return null;
    }

    private static List<Vec3> collectNearbyFloorSpots(LivingEntity target) {
        List<Vec3> spots = new ArrayList<>();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double x = (double) (target.getBlockX() + dx) + 0.5;
                double z = (double) (target.getBlockZ() + dz) + 0.5;
                Double floorY = InfernoMovementSimulator.INSTANCE.findStandableFloorY(x, z, target.getY() + 1.0, 2.5);
                if (floorY != null) {
                    spots.add(new Vec3(x, floorY, z));
                }
            }
        }
        return spots;
    }

    static boolean shouldJumpAttackAirborne(InfernoMover self) {
        LivingEntity focus = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
        if (focus == null || focus.getVehicle() != null) {
            return false;
        }
        if (!self.isTargetAirborneLong()
            || BlazeSlayerInfernoSkipper.INSTANCE.hasVecHolder()
            || InfernoBossController.INSTANCE.getTimestamp() < InfernoMover.nextJumpAttackTick
            || InfernoSlayerFeature.INSTANCE.getEntry() != null
            || !MinecraftAccessor.getPlayer().onGround()
            || self.isTargetInReachFromPlayer(focus)
            || self.hasUrgentHazard()) {
            return false;
        }
        PlayerPhysicsSimulator sim = SlayerFootworkController.COMPANION.getPosition();
        InfernoMover.INPUT_JUMP.applyPlayerPhysicsSimulator(sim);
        sim.processTargetExtended();
        WalkPathExecutor.Controls neutral = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        for (int tick = 1; tick < 13 && !sim.isEnabled(); tick++) {
            if (self.isInReachWithSight(focus, sim.getPosition())) {
                InfernoMover.nextJumpAttackTick = InfernoBossController.INSTANCE.getTimestamp() + 10L;
                double dy = NebulaRuntime.computeDistance(focus.getY() - MinecraftAccessor.getPlayer().getY(), 1);
                NebulaChatLogger.logText("Inferno Mover", "Jumping at #" + focus.getId() + ", " + dy + " up, in reach " + tick + "t into the jump");
                return true;
            }
            neutral.applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
        }
        return false;
    }

    static boolean checkDemonSpotSafety(InfernoMover self, Vec3 spot, AABB demonHitbox, Vec3 quaziiPos) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        AABB playerBounds = player.getBoundingBox().move(spot.subtract(player.position()));
        double timestamp = (double) InfernoBossController.INSTANCE.getTimestamp();
        if (InfernoHazardTracker.invokeWithDefaults(
            InfernoHazardTracker.INSTANCE, playerBounds, playerBounds, timestamp, timestamp + 60.0, null, 16, null
        )) {
            return false;
        }
        if (!self.hasExtendedSightToBox(spot.add(0.0, 1.62, 0.0), demonHitbox)) {
            return false;
        }
        double minRingRadius = InfernoMover.DEMON_RING_RANGE.getStart().doubleValue();
        Collection<InfernoBossController.QuaziiKind> walledKinds = InfernoBossController.INSTANCE.getAltEntries();
        for (InfernoBossController.QuaziiKind kind : walledKinds) {
            Vec3 pos = InfernoBossController.INSTANCE.getSecondaryEntries().get(kind);
            if (pos != null && WorldUtils.horizontalDistance(spot, pos) < minRingRadius) {
                return false;
            }
        }
        if (!InfernoSlayerFeature.INSTANCE.getDodgeBeam()) {
            return true;
        }
        return WorldUtils.horizontalDistance(spot, quaziiPos) >= 2.2 && !self.isDiagonalBlockAlignment(spot, quaziiPos);
    }
}
