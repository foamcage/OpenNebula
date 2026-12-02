package zip.nebula.client.feature.combat.weapons.ballistics;

import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

public final class BowBallisticSolver {

    private BowBallisticSolver() {
    }

    public static double computeLeadTicks(BowWeaponHandler.TargetMotionTracker tracker) {
        return ServerPingTracker.INSTANCE.getDistancePrimary() / 50.0
            + (double) Math.min(tracker.getTicksSinceMove(), tracker.getUpdateIntervalTicks())
            + 0.5;
    }

    public static double computeInaccuracyDeflation(BowWeaponHandler handler, double boxWidth, double distance, double scatterDegrees) {
        if (handler.settings.isExplosiveArrows()) {
            return 0.5;
        }
        double spreadRadius = distance * Math.tan(Math.toRadians(scatterDegrees));
        return Math.min(Math.max(0.2, spreadRadius), boxWidth * 0.4);
    }

    public static double computeAimToleranceRadius(BowWeaponHandler handler, LivingEntity entity, Vec3 aimOffset, double flightTicks) {
        if (handler.settings.isExplosiveArrows()) {
            return 0.8;
        }
        double solverMargin = BowTrajectorySolver.INSTANCE.margin((int) Math.ceil(flightTicks));
        double horizontalClearance = (double) entity.getBbWidth() / 2.0 + solverMargin - Math.hypot(aimOffset.x, aimOffset.z);
        double verticalClearance = Math.min(aimOffset.y, (double) entity.getBbHeight() - aimOffset.y) + solverMargin;
        double maxRadius = handler.settings.isLeadTarget() ? 0.5 : 1.2;
        return RangesKt.coerceIn(Math.min(horizontalClearance, verticalClearance) * 0.45, 0.1, maxRadius);
    }

    public static boolean landsOnBox(BowWeaponHandler handler, Vec3 spawnOrigin, Vec3 initialVelocity, AABB bounds, double deflation) {
        BowTrajectorySolver.TrajectoryImpact impact = BowTrajectorySolver.traceMovingTargetDefault(
            BowTrajectorySolver.INSTANCE,
            spawnOrigin,
            initialVelocity,
            tickObj -> BowWeaponHandler.deflateTargetBox(bounds, deflation, KotlinReflectBridge.unboxInt(tickObj)),
            0,
            8,
            null
        );
        if (impact == null) {
            return false;
        }
        if (!impact.isHitTarget() && handler.settings.isExplosiveArrows()) {
            return handler.checkExplosiveSplashLine(impact.getPreviousPoint(), bounds, bounds.getBottomCenter(), 3.0 - deflation);
        }
        return impact.isHitTarget();
    }

    public static boolean landsOnTrackedTarget(
        BowWeaponHandler handler,
        Vec3 spawnOrigin,
        Vec3 initialVelocity,
        BowWeaponHandler.TargetMotionTracker tracker,
        double leadTicks,
        double deflation
    ) {
        BowTrajectorySolver.TrajectoryImpact impact = BowTrajectorySolver.traceMovingTargetDefault(
            BowTrajectorySolver.INSTANCE,
            spawnOrigin,
            initialVelocity,
            tickObj -> BowWeaponHandler.predictDeflatedBox(tracker, leadTicks, deflation, KotlinReflectBridge.unboxInt(tickObj)),
            0,
            8,
            null
        );
        if (impact == null) {
            return false;
        }
        if (!impact.isHitTarget() && handler.settings.isExplosiveArrows()) {
            Vec3 predictedPos = tracker.predictPosition(leadTicks + (double) impact.getTick());
            return handler.checkExplosiveSplashLine(
                impact.getPreviousPoint(),
                tracker.getBoundingBoxAt(predictedPos),
                predictedPos,
                3.0 - deflation
            );
        }
        return impact.isHitTarget();
    }

    public static boolean checkArrowsLand(
        BowWeaponHandler handler,
        Rotation rotation,
        BowWeaponHandler.TargetMotionTracker tracker,
        String weaponId,
        boolean testMultiSpread
    ) {
        Vec3 spawnOrigin = BowTrajectorySolver.arrowSpawnOriginDefault(BowTrajectorySolver.INSTANCE, null, 1, null);
        BowStats bowStats = BowStats.COMPANION.resolveBowStatsForLabel(weaponId);
        double leadTicks = computeLeadTicks(tracker);
        double deflation = computeInaccuracyDeflation(
            handler,
            tracker.getEntity().getBbWidth(),
            spawnOrigin.distanceTo(tracker.getEntity().position()),
            bowStats.getScatter()
        );
        if (!testMultiSpread) {
            Vec3 velocity = BowTrajectorySolver.INSTANCE.initialVelocity(rotation, bowStats.getSpeed());
            return landsOnTrackedTarget(handler, spawnOrigin, velocity, tracker, leadTicks, deflation);
        }
        return handler.evaluateMultiArrowSpread(
            spawnOrigin,
            rotation,
            bowStats,
            (origin, vel, delayTicks) -> BowWeaponHandler.testTrackedArrowLanding(
                handler,
                tracker,
                leadTicks,
                deflation,
                (Vec3) origin,
                (Vec3) vel,
                KotlinReflectBridge.unboxInt(delayTicks)
            )
        );
    }

    public static BallisticCandidate solveCandidateOffset(
        BowWeaponHandler handler,
        Vec3 spawnOrigin,
        double arrowSpeed,
        BowWeaponHandler.TargetMotionTracker tracker,
        double leadTicks,
        Vec3 aimOffset
    ) {
        BowTrajectorySolver.AimSolution trajectory = BowTrajectorySolver.INSTANCE.solveLeadingAim(
            spawnOrigin,
            arrowSpeed,
            flightTicksObj -> BowWeaponHandler.predictTargetPoint(
                tracker,
                leadTicks,
                aimOffset,
                KotlinReflectBridge.unboxDouble(flightTicksObj)
            )
        );
        if (trajectory == null) {
            return null;
        }
        Vec3 interceptPos = tracker.predictPosition(leadTicks + trajectory.getFlightTicks()).add(aimOffset);
        boolean willHit = BowWeaponHandler.landsOnTrackedDefault(
            handler,
            spawnOrigin,
            trajectory.getVelocity(),
            tracker,
            leadTicks,
            0.0,
            16,
            null
        );
        return new BallisticCandidate(trajectory, interceptPos, willHit);
    }

    public static BowWeaponHandler.ShotSolution solveShotForEntity(BowWeaponHandler handler, LivingEntity entity) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        int tickCount = player.tickCount;
        BowWeaponHandler.ShotSolution existing = handler.cachedSolution;
        if (existing != null && existing.getTick() == tickCount && existing.getEntity() == entity) {
            return existing;
        }

        BowWeaponHandler.TargetMotionTracker tracker = handler.obtainMotionTracker(entity);
        tracker.update(tickCount);

        Vec3 eyePos = player.getEyePosition();
        Vec3 spawnOrigin = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(eyePos);
        double arrowSpeed = BowStats.COMPANION.resolveBowStatsForLabel(handler.resolveHeldWeaponId()).getSpeed();
        boolean leftClickOnly = (Boolean) handler.settings.getUseLeftClick().invoke()
            && !(Boolean) handler.settings.getUseRightClick().invoke();
        double leadTicks = computeLeadTicks(tracker) + (leftClickOnly ? 1.0 : 0.0);

        Vec3 targetOffset = selectOrRollDesiredOffset(handler, entity);
        Vec3 blendedOffset = handler.smoothedAimOffset != null
            ? handler.smoothedAimOffset.add(targetOffset.subtract(handler.smoothedAimOffset).scale(0.3))
            : targetOffset;

        OffsetSelection selection = selectBestOffsetCandidate(
            handler,
            entity,
            spawnOrigin,
            arrowSpeed,
            tracker,
            leadTicks,
            targetOffset,
            blendedOffset
        );

        handler.smoothedAimOffset = selection.chosenOffset();
        return buildAndCacheShotSolution(handler, tickCount, entity, eyePos, leadTicks, selection);
    }

    private static Vec3 selectOrRollDesiredOffset(BowWeaponHandler handler, LivingEntity entity) {
        if (handler.desiredAimOffset != null) {
            handler.aimOffsetHoldTicks--;
            if (handler.aimOffsetHoldTicks > 0) {
                return handler.desiredAimOffset;
            }
        }
        Vec3 rolled = handler.sampleAimOffset(entity);
        handler.desiredAimOffset = rolled;
        handler.aimOffsetHoldTicks = Random.Default.nextInt(30, 81);
        return rolled;
    }

    private static OffsetSelection selectBestOffsetCandidate(
        BowWeaponHandler handler,
        LivingEntity entity,
        Vec3 spawnOrigin,
        double arrowSpeed,
        BowWeaponHandler.TargetMotionTracker tracker,
        double leadTicks,
        Vec3 targetOffset,
        Vec3 blendedOffset
    ) {
        Vec3 chosenOffset = blendedOffset;
        BallisticCandidate candidate = solveCandidateOffset(handler, spawnOrigin, arrowSpeed, tracker, leadTicks, blendedOffset);
        boolean snapRotation = false;

        if ((candidate == null || !candidate.isWillHit()) && !Objects.equals(blendedOffset, targetOffset)) {
            BallisticCandidate unblended = solveCandidateOffset(handler, spawnOrigin, arrowSpeed, tracker, leadTicks, targetOffset);
            if (unblended != null && unblended.isWillHit()) {
                chosenOffset = targetOffset;
                candidate = unblended;
            }
        }

        if (candidate == null || !candidate.isWillHit()) {
            int cooldown = handler.offsetRescanCooldown;
            handler.offsetRescanCooldown = cooldown - 1;
            if (cooldown <= 0) {
                Pair<Vec3, BallisticCandidate> fallback = findFirstHittingFallback(
                    handler,
                    entity,
                    targetOffset,
                    spawnOrigin,
                    arrowSpeed,
                    tracker,
                    leadTicks
                );
                if (fallback != null) {
                    chosenOffset = fallback.getFirst();
                    candidate = fallback.getSecond();
                    handler.desiredAimOffset = chosenOffset;
                    handler.aimOffsetHoldTicks = Random.Default.nextInt(30, 81);
                    snapRotation = true;
                } else {
                    handler.offsetRescanCooldown = 3;
                }
            }
        }

        return new OffsetSelection(chosenOffset, candidate, snapRotation);
    }

    private static Pair<Vec3, BallisticCandidate> findFirstHittingFallback(
        BowWeaponHandler handler,
        LivingEntity entity,
        Vec3 referenceOffset,
        Vec3 spawnOrigin,
        double arrowSpeed,
        BowWeaponHandler.TargetMotionTracker tracker,
        double leadTicks
    ) {
        List fallbackOffsets = handler.buildFallbackOffsets(entity, referenceOffset);
        for (Object item : fallbackOffsets) {
            Vec3 fallbackOffset = (Vec3) item;
            BallisticCandidate solved = solveCandidateOffset(handler, spawnOrigin, arrowSpeed, tracker, leadTicks, fallbackOffset);
            if (solved != null && solved.isWillHit()) {
                return TuplesKt.to(fallbackOffset, solved);
            }
        }
        return null;
    }

    private static BowWeaponHandler.ShotSolution buildAndCacheShotSolution(
        BowWeaponHandler handler,
        int tickCount,
        LivingEntity entity,
        Vec3 eyePos,
        double leadTicks,
        OffsetSelection selection
    ) {
        Vec3 chosenOffset = selection.chosenOffset();
        BallisticCandidate candidate = selection.candidate();
        boolean snapRotation = selection.snapRotation();

        Rotation solvedRotation = candidate != null && candidate.getTrajectory() != null
            ? candidate.getTrajectory().getRotation()
            : null;
        Rotation directRotation = Rotation.COMPANION.resolveRotationSecondary(entity.position().add(chosenOffset), eyePos);
        if (shouldSnapForNonLinearShift(handler.cachedSolution, entity, solvedRotation, directRotation)) {
            snapRotation = true;
        }

        boolean willHit = candidate != null && candidate.isWillHit();
        Vec3 worldAimPoint = null;
        double flightTicks = 0.0;
        if (candidate != null && candidate.getTrajectory() != null) {
            BowTrajectorySolver.AimSolution trajectory = candidate.getTrajectory();
            worldAimPoint = eyePos.add(trajectory.getRotation().getPosition().scale(eyePos.distanceTo(candidate.getInterceptPos())));
            flightTicks = trajectory.getFlightTicks();
        }

        double toleranceRadius = computeAimToleranceRadius(handler, entity, chosenOffset, flightTicks);
        BowWeaponHandler.ShotSolution solution = new BowWeaponHandler.ShotSolution(
            tickCount, entity, solvedRotation, directRotation, willHit,
            chosenOffset, worldAimPoint, toleranceRadius, flightTicks, leadTicks, snapRotation
        );
        handler.cachedSolution = solution;
        return solution;
    }

    private static boolean shouldSnapForNonLinearShift(
        BowWeaponHandler.ShotSolution previous,
        LivingEntity entity,
        Rotation solvedRotation,
        Rotation directRotation
    ) {
        if (solvedRotation == null || previous == null || previous.getEntity() != entity || previous.getSolvedRotation() == null) {
            return false;
        }
        Rotation solvedDelta = previous.getSolvedRotation().resolveRotationSecondary(solvedRotation);
        Rotation directDelta = previous.getDirectRotation().resolveRotationSecondary(directRotation);
        float shift = (float) Math.hypot(solvedDelta.getYaw() - directDelta.getYaw(), solvedDelta.getPitch() - directDelta.getPitch());
        return shift > 2.5F;
    }

    private record OffsetSelection(Vec3 chosenOffset, BallisticCandidate candidate, boolean snapRotation) {
    }

    public record BallisticCandidate(BowTrajectorySolver.AimSolution trajectory, Vec3 interceptPos, boolean willHit) {

        public BowTrajectorySolver.AimSolution getTrajectory() {
            return this.trajectory;
        }

        public Vec3 getInterceptPos() {
            return this.interceptPos;
        }

        public boolean isWillHit() {
            return this.willHit;
        }
    }
}
