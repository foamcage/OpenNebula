package zip.nebula.client.util.math;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.dungeonutils.m7.ArrowSolution;
import zip.nebula.client.feature.dungeonutils.m7.ArrowTrajectorySolver;
import zip.nebula.client.feature.dungeonutils.m7.ArrowVector;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

public final class BowTrajectorySolver {
    public static final BowTrajectorySolver INSTANCE = new BowTrajectorySolver();
    private static final double DRAG = 0.99;
    private static final double GRAVITY = 0.05;

    public final double margin(int tick) {
        return RangesKt.coerceIn((double) (tick - 2) / 20.0, 0.0, 0.3);
    }

    public final Vec3 arrowSpawnOrigin(Vec3 eyePos) {
        return eyePos.subtract(0.0, 0.1, 0.0);
    }

    public static Vec3 arrowSpawnOriginDefault(
            BowTrajectorySolver solver,
            Vec3 eyePos,
            int mask,
            Object marker
    ) {
        Vec3 resolvedEye = (mask & 1) != 0 ? MinecraftAccessor.getPlayer().getEyePosition() : eyePos;
        return solver.arrowSpawnOrigin(resolvedEye);
    }

    public final Vec3 initialVelocity(Rotation rotation, double speed) {
        return rotation.getPosition().scale(speed);
    }

    public final Vec3 simulatePosition(Vec3 origin, Vec3 initialVel, int ticks) {
        Vec3 pos = origin;
        Vec3 vel = initialVel;
        for (int i = 0; i < ticks; i++) {
            pos = pos.add(vel);
            vel = stepVelocity(vel);
        }
        return pos;
    }

    public final Vec3 simulateUnobstructedPosition(Vec3 origin, Vec3 initialVel, int ticks) {
        ClientLevel level = MinecraftAccessor.getLevel();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (level == null || player == null) {
            return null;
        }

        Vec3 pos = origin;
        Vec3 vel = initialVel;
        for (int i = 0; i < ticks; i++) {
            Vec3 nextPos = pos.add(vel);
            if (INSTANCE.clipBlock(level, player, pos, nextPos) != null) {
                return null;
            }
            pos = nextPos;
            vel = stepVelocity(vel);
        }
        return pos;
    }

    public final TrajectoryImpact traceMovingTarget(
            Vec3 origin,
            Vec3 initialVel,
            Function1 targetBoxAtTick,
            int maxTicks
    ) {
        ClientLevel level = MinecraftAccessor.getLevel();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (level == null || player == null) {
            return null;
        }

        Vec3 pos = origin;
        Vec3 vel = initialVel;
        AABB initialBox = (AABB) targetBoxAtTick.invoke(1);
        double maxHorizontalDistance = initialBox.getCenter().subtract(origin).horizontalDistance() + 2.0;

        for (int tick = 1; tick <= maxTicks; tick++) {
            Vec3 nextPos = pos.add(vel);
            BlockHitResult blockHit = this.clipBlock(level, player, pos, nextPos);
            Vec3 segmentEnd = resolveHitOrFallback(blockHit, nextPos);
            AABB targetBox = (AABB) targetBoxAtTick.invoke(tick);

            Vec3 targetHit = this.clipTargetBox(level, player, targetBox, pos, segmentEnd, this.margin(tick));
            if (targetHit != null) {
                return new TrajectoryImpact(targetHit, pos, true, tick);
            }
            if (blockHit != null) {
                return new TrajectoryImpact(blockHit.getLocation(), pos, false, tick);
            }
            if (nextPos.subtract(origin).horizontalDistance() > maxHorizontalDistance) {
                return null;
            }
            pos = nextPos;
            vel = stepVelocity(vel);
        }
        return null;
    }

    public static TrajectoryImpact traceMovingTargetDefault(
            BowTrajectorySolver solver,
            Vec3 origin,
            Vec3 initialVel,
            Function1 targetBoxAtTick,
            int maxTicks,
            int mask,
            Object marker
    ) {
        int resolvedMaxTicks = (mask & 8) != 0 ? 60 : maxTicks;
        return solver.traceMovingTarget(origin, initialVel, targetBoxAtTick, resolvedMaxTicks);
    }

    public final MultiTargetHit traceMultipleTargets(
            Vec3 origin,
            Vec3 initialVel,
            List targets,
            int maxTicks,
            Function1 continuePredicate,
            Function1 marginAtTick
    ) {
        ClientLevel level = MinecraftAccessor.getLevel();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (level == null || player == null) {
            return null;
        }

        Vec3 pos = origin;
        Vec3 vel = initialVel;
        for (int tick = 1; tick <= maxTicks; tick++) {
            Vec3 nextPos = pos.add(vel);
            BlockHitResult blockHit = this.clipBlock(level, player, pos, nextPos);
            Vec3 segmentEnd = resolveHitOrFallback(blockHit, nextPos);
            double tickMargin = ((Number) marginAtTick.invoke(tick)).doubleValue();

            MultiTargetHit closestHit = this.findClosestTargetHit(level, player, targets, pos, segmentEnd, tick, tickMargin);
            if (closestHit != null) {
                return closestHit;
            }
            if (blockHit != null) {
                return new MultiTargetHit(blockHit.getLocation(), tick, blockHit.getBlockPos(), -1);
            }
            if (!(Boolean) continuePredicate.invoke(nextPos)) {
                return null;
            }
            pos = nextPos;
            vel = stepVelocity(vel);
        }
        return null;
    }

    private MultiTargetHit findClosestTargetHit(
            Level level,
            Entity entity,
            List targets,
            Vec3 start,
            Vec3 end,
            int tick,
            double inflation
    ) {
        MultiTargetHit bestHit = null;
        double bestDistSq = Double.MAX_VALUE;
        int index = 0;
        for (Object item : targets) {
            int currentIndex = index++;
            if (currentIndex < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            AABB bounds = (AABB) item;
            Vec3 hitPoint = INSTANCE.clipTargetBox(level, entity, bounds, start, end, inflation);
            if (hitPoint == null) {
                continue;
            }
            double distSq = start.distanceToSqr(bounds.getBottomCenter());
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                bestHit = new MultiTargetHit(hitPoint, tick, null, currentIndex);
            }
        }
        return bestHit;
    }

    public static MultiTargetHit traceMultipleTargetsDefault(
            BowTrajectorySolver solver,
            Vec3 origin,
            Vec3 initialVel,
            List targets,
            int maxTicks,
            Function1 continuePredicate,
            Function1 marginAtTick,
            int mask,
            Object marker
    ) {
        int resolvedMaxTicks = (mask & 8) != 0 ? 100 : maxTicks;
        Function1 resolvedMargin = (mask & 32) != 0
                ? (tickArg -> solver.margin(KotlinReflectBridge.unboxInt(tickArg)))
                : marginAtTick;
        return solver.traceMultipleTargets(origin, initialVel, targets, resolvedMaxTicks, continuePredicate, resolvedMargin);
    }

    private BlockHitResult clipBlock(Level level, Entity entity, Vec3 from, Vec3 to) {
        ClipContext context = new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity);
        BlockHitResult hit = level.clip(context);
        return hit.getType() != HitResult.Type.MISS ? hit : null;
    }

    private Vec3 clipTargetBox(Level level, Entity entity, AABB bounds, Vec3 from, Vec3 to, double inflation) {
        Vec3 directHit = bounds.clip(from, to).orElse(null);
        if (directHit != null) {
            return directHit;
        }
        if (inflation <= 0.0) {
            return null;
        }
        Vec3 inflatedHit = bounds.inflate(inflation).clip(from, to).orElse(null);
        if (inflatedHit == null) {
            return null;
        }
        Vec3 center = bounds.getCenter();
        BlockHitResult obstruction = this.clipBlock(level, entity, inflatedHit, center);
        Vec3 centerReach = resolveHitOrFallback(obstruction, center);
        return bounds.clip(inflatedHit, centerReach).orElse(null);
    }

    private static Vec3 resolveHitOrFallback(BlockHitResult hit, Vec3 fallback) {
        if (hit == null) {
            return fallback;
        }
        Vec3 location = hit.getLocation();
        return location != null ? location : fallback;
    }

    private static Vec3 stepVelocity(Vec3 velocity) {
        return velocity.scale(DRAG).subtract(0.0, GRAVITY, 0.0);
    }

    public final AimSolution solveLeadingAim(Vec3 origin, double speed, Function1 predictTargetAtTicks) {
        double estimatedTicks = ((Vec3) predictTargetAtTicks.invoke(0.0)).distanceTo(origin) / speed;
        ArrowVector velocity = null;
        ArrowVector originVec = new ArrowVector(origin.x, origin.y, origin.z);

        for (int iter = 0; iter < 4; iter++) {
            Vec3 predictedPos = (Vec3) predictTargetAtTicks.invoke(estimatedTicks);
            ArrowVector targetVec = new ArrowVector(predictedPos.x, predictedPos.y, predictedPos.z);
            ArrowSolution solution = ArrowTrajectorySolver.INSTANCE.resolveArrowSolution(originVec, targetVec, speed);
            if (solution == null) {
                return null;
            }
            boolean converged = Math.abs(solution.getFlightTicks() - estimatedTicks) < 0.01;
            velocity = solution.getVelocity();
            estimatedTicks = solution.getFlightTicks();
            if (converged) {
                break;
            }
        }

        if (velocity == null) {
            return null;
        }
        Vec3 velocityVec = new Vec3(velocity.getX(), velocity.getY(), velocity.getZ());
        Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(origin.add(velocityVec), origin);
        return new AimSolution(rotation, velocityVec, estimatedTicks);
    }

    public static final class MultiTargetHit {
        public static final int STABILITY = 8;
        public final Vec3 hitPoint;
        public final int tick;
        public final BlockPos hitBlock;
        public final int targetIndex;

        public MultiTargetHit(Vec3 hitPoint, int tick, BlockPos hitBlock, int targetIndex) {
            this.hitPoint = hitPoint;
            this.tick = tick;
            this.hitBlock = hitBlock;
            this.targetIndex = targetIndex;
        }

        public final BlockPos getHitBlock() {
            return this.hitBlock;
        }

        public final int getTargetIndex() {
            return this.targetIndex;
        }
    }

    public static final class AimSolution {
        @JvmField
        public static final int STABILITY = 8;
        public final Rotation rotation;
        public final Vec3 velocity;
        public final double flightTicks;

        public AimSolution(Rotation rotation, Vec3 velocity, double flightTicks) {
            this.rotation = rotation;
            this.velocity = velocity;
            this.flightTicks = flightTicks;
        }

        public final Rotation getRotation() {
            return this.rotation;
        }

        public final Vec3 getVelocity() {
            return this.velocity;
        }

        public final double getFlightTicks() {
            return this.flightTicks;
        }
    }

    public static final class TrajectoryImpact {
        @JvmField
        public static final int STABILITY = 8;
        public final Vec3 hitPoint;
        public final Vec3 previousPoint;
        public final boolean hitTarget;
        public final int tick;

        public TrajectoryImpact(Vec3 hitPoint, Vec3 previousPoint, boolean hitTarget, int tick) {
            this.hitPoint = hitPoint;
            this.previousPoint = previousPoint;
            this.hitTarget = hitTarget;
            this.tick = tick;
        }

        public final Vec3 getPreviousPoint() {
            return this.previousPoint;
        }

        public final boolean isHitTarget() {
            return this.hitTarget;
        }

        public final int getTick() {
            return this.tick;
        }
    }
}
