package zip.nebula.client.feature.slayer.inferno;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.slayer.BlazeSlayerInfernoSkipper;
import zip.nebula.client.feature.slayer.InfernoBossController;
import zip.nebula.client.feature.slayer.InfernoMover;
import zip.nebula.client.feature.slayer.InfernoSlayerFeature;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.MovePlan;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.MovePriority;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.TapGuard;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.TimedInput;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class InfernoPlanExecutor {

    private InfernoPlanExecutor() {
    }

    public static WalkPathExecutor.Controls stepActivePlan(InfernoMover mover) {
        MovePlan movePlan = InfernoMover.activePlan;
        if (movePlan == null) {
            return mover.computeIdleInput();
        }
        if (movePlan.getPriority() == MovePriority.HOP) {
            return stepHopPlan(mover, movePlan);
        }
        TimedInput timedInput = movePlan.getTimedInput();
        if (timedInput != null) {
            return stepTapPlan(mover, movePlan, timedInput);
        }
        return stepWalkPlan(mover, movePlan);
    }

    private static WalkPathExecutor.Controls stepWalkPlan(InfernoMover mover, MovePlan movePlan) {
        Vec3 walkTarget = movePlan.getWalkTarget();
        if (walkTarget == null) {
            WalkPathExecutor.Controls idle = mover.computeIdleInput();
            mover.dropPlanWithCooldown(movePlan, "no spot");
            return idle;
        }
        LivingEntity focus = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
        if (MinecraftAccessor.getPlayer().isSprinting()
            && focus != null
            && InfernoMover.distanceToEntityBoxDefault(mover, focus, null, 2, null) <= 6.0) {
            InfernoMover.lastOutputInput = new WalkPathExecutor.Controls(0, 0, false, false, false, true, 31, null);
            return InfernoMover.lastOutputInput;
        }
        InfernoMovementSimulator.SimulationOutcome outcome = InfernoMovementSimulator.INSTANCE.simulateWalkTo(
            walkTarget,
            mover.getLookAnchorPosition(),
            InfernoMover.lastOutputInput,
            mover.shouldSprint(),
            movePlan.getPriority().isAllowEdge(),
            mover.allowsBeamTanking(movePlan.getPriority())
        );
        boolean escapingBurnThroughRed = movePlan.getPriority().isAllowEdge()
            && Objects.equals(outcome.getFailureReason(), "red")
            && mover.isStandingInFireOrLava();
        if (!outcome.isSafe() && !escapingBurnThroughRed && !mover.canTankOutcome(movePlan.getPriority(), outcome)) {
            mover.dropPlanWithCooldown(movePlan, outcome.getFailureReason() + " at " + outcome.getTicks() + "t");
            return mover.computeIdleInput();
        }
        if (outcome.isCrossedBeam() || Objects.equals(outcome.getFailureReason(), "beam")) {
            mover.markTankingBeam();
        }
        PlayerPhysicsSimulator sim = SlayerFootworkController.COMPANION.getPosition();
        if (sim.isEnabled() && WorldUtils.horizontalDistance(sim.getPosition(), walkTarget) <= 0.6) {
            mover.endPlan(movePlan, "arrived");
            return mover.computeIdleInput();
        }
        InfernoMover.lastOutputInput = InfernoMovementSimulator.INSTANCE.steerToward(
            sim, walkTarget, InfernoMover.lastOutputInput, mover.shouldSprint()
        );
        return InfernoMover.lastOutputInput;
    }

    public static WalkPathExecutor.Controls stepHopPlan(InfernoMover mover, MovePlan movePlan) {
        boolean wasActiveHop = InfernoWaitController.INSTANCE.isSecondaryEntry();
        WalkPathExecutor.Controls controls = InfernoWaitController.INSTANCE.resolveSecondaryEntry(mover.getLookAnchorPosition());
        if (controls == null) {
            if (wasActiveHop) {
                long cooldownUntil = InfernoBossController.INSTANCE.getTimestamp() + 10L;
                InfernoMover.modeCooldowns.put(MovePriority.HOP, cooldownUntil);
                InfernoMover.modeCooldowns.put(MovePriority.BEAM, cooldownUntil);
                mover.endPlan(movePlan, "landed");
            } else {
                mover.dropPlanWithCooldown(movePlan, "no hop");
            }
            return mover.computeIdleInput();
        }
        if (Objects.equals(controls, InfernoWaitController.INSTANCE.getEntry())) {
            return mover.computeIdleInput();
        }
        InfernoMover.lastOutputInput = controls;
        return controls;
    }

    public static WalkPathExecutor.Controls stepTapPlan(
        InfernoMover mover,
        MovePlan movePlan,
        TimedInput timedInput
    ) {
        if (movePlan.getReleasedAtTick() < 0L) {
            String cutReason = checkTapInterruption(mover, movePlan, timedInput);
            if (cutReason == null) {
                movePlan.setElapsedTicks(movePlan.getElapsedTicks() + 1);
                if (movePlan.getElapsedTicks() >= timedInput.getTicks() && movePlan.getGuard() == null) {
                    movePlan.setReleasedAtTick(InfernoBossController.INSTANCE.getTimestamp());
                }
                InfernoMover.lastOutputInput = timedInput.getInput();
                return InfernoMover.lastOutputInput;
            }
            if (!cutReason.isEmpty()) {
                LivingEntity focus = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
                String suffix = focus != null ? ", " + mover.formatTargetTelemetry(focus) : "";
                NebulaChatLogger.logText("Inferno Mover", movePlan.getPriority() + " tap cut: " + cutReason + suffix);
            }
            movePlan.setReleasedAtTick(InfernoBossController.INSTANCE.getTimestamp());
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean stillSliding = Math.hypot(player.getDeltaMovement().x, player.getDeltaMovement().z) >= 0.03
            && InfernoBossController.INSTANCE.getTimestamp() - movePlan.getReleasedAtTick() < 8L;
        if (player.onGround() && !stillSliding) {
            mover.endPlan(movePlan, "settled");
            if (movePlan.getPriority() == MovePriority.SPOT || movePlan.getPriority() == MovePriority.REACH) {
                long cooldown = InfernoBossController.INSTANCE.getTimestamp()
                    + RangesKt.random(InfernoMover.SETTLE_COOLDOWN_TICKS, Random.Default);
                InfernoMover.modeCooldowns.put(MovePriority.SPOT, cooldown);
                InfernoMover.modeCooldowns.put(MovePriority.REACH, cooldown);
            }
        }
        return mover.computeIdleInput();
    }

    public static String checkTapInterruption(InfernoMover mover, MovePlan movePlan, TimedInput timedInput) {
        TapGuard guard = movePlan.getGuard();
        int remaining = timedInput.getTicks() - movePlan.getElapsedTicks();
        if (guard != null && movePlan.getElapsedTicks() > 0) {
            InfernoMovementSimulator.TapSimulationResult stopResult = InfernoMovementSimulator.INSTANCE.simulateInputTap(
                timedInput.getInput(), 0, movePlan.getPriority().isAllowEdge(), mover.allowsBeamTanking(movePlan.getPriority())
            );
            if (stopResult.getOutcome().isSafe() && Boolean.TRUE.equals(guard.getArrivedPredicate().invoke(stopResult.getEndPosition()))) {
                return remaining == 0 ? "" : "there after " + movePlan.getElapsedTicks() + "t of " + timedInput.getTicks() + "t";
            }
            if (remaining <= 0 && (movePlan.getElapsedTicks() >= 40 || !Boolean.TRUE.equals(guard.getShouldHoldSupplier().invoke()))) {
                return remaining == 0 ? "" : "held " + movePlan.getElapsedTicks() + "t";
            }
        }
        InfernoMovementSimulator.TapSimulationResult contResult = InfernoMovementSimulator.INSTANCE.simulateInputTap(
            timedInput.getInput(),
            Math.max(remaining, 1),
            movePlan.getPriority().isAllowEdge(),
            mover.allowsBeamTanking(movePlan.getPriority())
        );
        if (!contResult.getOutcome().isSafe()) {
            String heldNote = remaining < 0 ? ", held " + movePlan.getElapsedTicks() + "t" : "";
            return contResult.getOutcome().getFailureReason() + " at " + contResult.getOutcome().getTicks() + "t" + heldNote;
        }
        if (guard != null && !Boolean.TRUE.equals(guard.getSafetyPredicate().invoke(contResult.getEndPosition()))) {
            return "too close after " + movePlan.getElapsedTicks() + "t of " + timedInput.getTicks() + "t";
        }
        if (contResult.getOutcome().isCrossedBeam()) {
            mover.markTankingBeam();
        }
        return null;
    }

    public static boolean planWalkToBestSpot(InfernoMover mover, MovePriority priority, List<Vec3> spots) {
        Vec3 lookAnchor = mover.getLookAnchorPosition();
        boolean sprint = mover.shouldSprint();
        List<Pair<Vec3, InfernoMovementSimulator.SimulationOutcome>> evaluated = new ArrayList<>();
        for (Vec3 spot : spots) {
            InfernoMovementSimulator.SimulationOutcome outcome = InfernoMovementSimulator.INSTANCE.simulateWalkTo(
                spot, lookAnchor, InfernoMover.lastOutputInput, sprint, priority.isAllowEdge(), mover.allowsBeamTanking(priority)
            );
            if (outcome.isSafe() && !outcome.isCrossedBeam()) {
                String desc = (evaluated.size() + 1) + " of " + spots.size() + ", " + outcome.getTicks() + "t";
                return mover.activatePlan(new MovePlan(priority, spot), spot, desc);
            }
            evaluated.add(TuplesKt.to(spot, outcome));
        }
        return selectTankableWalkFallback(mover, priority, evaluated);
    }

    private static boolean selectTankableWalkFallback(
        InfernoMover mover,
        MovePriority priority,
        List<Pair<Vec3, InfernoMovementSimulator.SimulationOutcome>> evaluated
    ) {
        Pair<Vec3, InfernoMovementSimulator.SimulationOutcome> fallback = null;
        for (Pair<Vec3, InfernoMovementSimulator.SimulationOutcome> pair : evaluated) {
            InfernoMovementSimulator.SimulationOutcome outcome = pair.getSecond();
            if (outcome.isSafe() || mover.canTankOutcome(priority, outcome)) {
                fallback = pair;
                break;
            }
        }
        if (fallback == null) {
            InfernoMover.modeCooldowns.put(priority, InfernoBossController.INSTANCE.getTimestamp() + mover.getModeCooldownTicks(priority));
            String summary = evaluated.isEmpty() ? "no spots" : summarizeWalkOutcomes(evaluated);
            mover.logUniqueFailure(priority, "walk", summary);
            return false;
        }
        Vec3 target = fallback.component1();
        InfernoMovementSimulator.SimulationOutcome outcome = fallback.component2();
        if (outcome.isCrossedBeam() || Objects.equals(outcome.getFailureReason(), "beam")) {
            mover.markTankingBeam();
        }
        String reason = outcome.getFailureReason() != null ? outcome.getFailureReason() : "beam";
        return mover.activatePlan(new MovePlan(priority, target), target, "through the " + reason);
    }

    private static String summarizeWalkOutcomes(List<Pair<Vec3, InfernoMovementSimulator.SimulationOutcome>> evaluated) {
        List<String> reasons = new ArrayList<>(evaluated.size());
        for (Pair<Vec3, InfernoMovementSimulator.SimulationOutcome> pair : evaluated) {
            reasons.add(String.valueOf(pair.getSecond().getFailureReason()));
        }
        return InfernoTapPlanner.summarizeCounts(reasons);
    }

    public static Vec3 resolveSpotAt(InfernoMover mover, double x, double z, double yOffset) {
        double refY = mover.getReferenceGroundY();
        int maxRadius = (int) Math.ceil(Math.hypot(x - MinecraftAccessor.getPlayer().getX(), z - MinecraftAccessor.getPlayer().getZ()));
        double maxAbove = yOffset + 0.6;
        for (int delta = 0; delta <= maxRadius; delta++) {
            Vec3 above = tryFloorAt(x, z, refY + (double) delta, yOffset, maxAbove);
            if (above != null) {
                return above;
            }
            Vec3 below = tryFloorAt(x, z, refY - (double) delta, yOffset, maxAbove);
            if (below != null) {
                return below;
            }
        }
        return null;
    }

    private static Vec3 tryFloorAt(double x, double z, double baseY, double yOffset, double maxAbove) {
        Double floorY = InfernoMovementSimulator.findStandableFloorYDefault(
            InfernoMovementSimulator.INSTANCE, x, z, baseY + yOffset, 0.0, 8, null
        );
        if (floorY == null) {
            return null;
        }
        double diff = floorY - baseY;
        if (diff >= -0.6 && diff <= maxAbove) {
            return new Vec3(x, floorY, z);
        }
        return null;
    }

    public static LivingEntity findTooCloseEntity(int tooCloseTicks) {
        if (BlazeSlayerInfernoSkipper.INSTANCE.getEntity() != null) {
            return null;
        }
        LivingEntity quazii = (LivingEntity) InfernoBossController.INSTANCE.getEntries().get(InfernoBossController.QuaziiKind.QUAZII);
        if (quazii != null
            && InfernoSlayerFeature.INSTANCE.getDodgeBeam()
            && quazii.getVehicle() == null
            && WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), quazii.position()) < 1.6) {
            return quazii;
        }
        LivingEntity focus = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
        if (focus != null && InfernoBossController.INSTANCE.getEntries().containsValue(focus) && tooCloseTicks >= 5) {
            return focus;
        }
        return null;
    }
}
