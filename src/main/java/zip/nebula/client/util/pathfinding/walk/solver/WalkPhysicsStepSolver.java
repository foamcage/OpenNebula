package zip.nebula.client.util.pathfinding.walk.solver;

import java.util.ArrayList;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutorSolver;
import zip.nebula.client.util.pathfinding.walk.WalkPathModels;
import zip.nebula.client.util.pathfinding.walk.WalkPathParkour;
import zip.nebula.client.util.player.MinecraftAccessor;

/** Physics trajectory, movement impulse, and step-reachability solver routines for {@link WalkPathExecutor}. */
public final class WalkPhysicsStepSolver {
    private WalkPhysicsStepSolver() {}

    public static WalkPathModels.SecondaryPositionEntry resolveStepChain(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        int idx,
        WalkPathModels.AlternateStateData initialArc,
        boolean onGroundOrJump,
        boolean sprintAllowed
    ) {
        int bestIndex = idx;
        WalkPathModels.AlternateStateData bestArc = initialArc;
        Vec3 rawDir = self.secondaryClientClass.horizontalSegmentDirection(idx);
        Vec3 baseDir = rawDir != null ? rawDir.normalize() : null;
        if (baseDir == null) {
            return WalkPathExecutorSolver.resolveLandingStep(self, sim, bestIndex, bestArc, sprintAllowed);
        }
        int lastIndex = CollectionsKt.getLastIndex(self.walkConfig.getItems());
        for (int next = idx + 1; next <= lastIndex; next++) {
            WalkPathModels.AlternateStateData candidateArc = tryExtendStepTo(
                self, sim, next, baseDir, onGroundOrJump
            );
            if (candidateArc == null) {
                break;
            }
            if (self.secondaryClientClass.waypointAt(next).y > self.secondaryClientClass.waypointAt(bestIndex).y + 0.5) {
                bestIndex = next;
                bestArc = candidateArc;
            }
        }
        return WalkPathExecutorSolver.resolveLandingStep(self, sim, bestIndex, bestArc, sprintAllowed);
    }

    private static WalkPathModels.AlternateStateData tryExtendStepTo(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        int index,
        Vec3 baseDir,
        boolean onGroundOrJump
    ) {
        KeyNode node = (KeyNode) self.walkConfig.getItems().get(index);
        double waypointY = self.secondaryClientClass.waypointAt(index).y;
        double prevY = self.secondaryClientClass.waypointAt(index - 1).y;
        if (node.isLiquidlike() || node.isClimbable() || waypointY < prevY - 0.5) {
            return null;
        }
        Vec3 segDir = self.secondaryClientClass.horizontalSegmentDirection(index);
        if (segDir == null) {
            return null;
        }
        Vec3 normDir = segDir.normalize();
        if (normDir == null || normDir.dot(baseDir) < 0.5) {
            return null;
        }
        WalkPathModels.AlternateStateData arc = resolveVerticalArc(self, sim, index, waypointY, onGroundOrJump);
        if (arc == null) {
            return null;
        }
        Vec3 target = self.secondaryClientClass.waypointAt(index);
        if (!canReachHorizontally(self, sim, target, arc.getCount(), onGroundOrJump)) {
            return null;
        }
        return arc;
    }

    public static WalkPathModels.PositionEntry resolveRunUpPosition(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        WalkPathModels.PrimaryPositionEntry entry,
        Vec3 toTarget
    ) {
        double stepDist = entry.getDistance();
        if (!(stepDist > 1.0E-4)) {
            return null;
        }
        double horizDist = toTarget.horizontalDistance();
        double targetAngle = Math.toDegrees(Math.atan2(-toTarget.x, toTarget.z));
        boolean useTriangleArc = !(horizDist > 2.0 * stepDist) && !(Math.abs(horizDist - stepDist) < 0.005);
        double spread = useTriangleArc ? Math.toDegrees(Math.acos(horizDist / (2.0 * stepDist))) : 0.0;
        float jumpYaw = entry.getClientClass().getJump().getYaw();
        List<WalkPathModels.PositionEntry> options = spread == 0.0
            ? CollectionsKt.listOf(WalkPathExecutorSolver.computeFactor(jumpYaw, self, sim, targetAngle))
            : CollectionsKt.listOf(
                WalkPathExecutorSolver.computeFactor(jumpYaw, self, sim, targetAngle + spread),
                WalkPathExecutorSolver.computeFactor(jumpYaw, self, sim, targetAngle - spread)
            );
        for (WalkPathModels.PositionEntry option : options) {
            if (WalkCandidateWorldSolver.isStandableAt(self, sim.getPosition().add(option.getPosition()))) {
                return option;
            }
        }
        return CollectionsKt.first(options);
    }

    public static WalkPathExecutor.Controls resolveTrackControls(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        int idx,
        WalkPathParkour parkour,
        Vec3 target,
        WalkPathExecutor.Controls previousControls,
        float yawHint
    ) {
        boolean inLiquid = sim.isPendingEnabled() || (sim.isInternalEnabled() && sim.isStateInternal());
        Vec3 toTarget = target.subtract(sim.getPosition());
        double horizDist = toTarget.horizontalDistance();
        Vec3 steerVec = parkour.getPrimaryStateValue() == WalkPathModels.Mode.BRAKE
            ? sim.getSecondaryPosition().scale(-1.0)
            : toTarget;
        float targetYaw = steerVec.horizontalDistanceSqr() < 1.0E-8
            ? sim.getFactorAlt()
            : (float) Math.toDegrees(Math.atan2(-steerVec.x, steerVec.z));
        float yawError = Mth.wrapDegrees(targetYaw + parkour.getFactor() - sim.getFactorAlt());
        double sectorRad = Math.abs(yawError) < 30.0F
            ? 0.0
            : (double) ((float) Math.floor((yawError + 22.5F) / 45.0F)) * Math.PI / 4.0;
        int forward = RangesKt.coerceIn(MathKt.roundToInt(Math.cos(sectorRad)), -1, 1);
        int strafe = -RangesKt.coerceIn(MathKt.roundToInt(Math.sin(sectorRad)), -1, 1);
        double verticalLead = target.y - sim.getDistanceAlternate() - sim.getSecondaryPosition().y * 4.0;
        int verticalIntent = resolveVerticalIntent(parkour.getCount(), verticalLead);
        int[] adjusted = adjustForwardAndStrafe(
            self, parkour, inLiquid, horizDist, toTarget.y, steerVec, yawError, verticalIntent, forward, strafe, previousControls
        );
        forward = adjusted[0];
        strafe = adjusted[1];
        boolean descendInLiquid = inLiquid && forward <= 0 && !sim.isEnabled();
        boolean wantsSneak = (verticalIntent < 0 && !sim.isEnabled()) || descendInLiquid;
        WalkPathExecutor.Controls sneakProbe = new WalkPathExecutor.Controls(
            forward, strafe, false, true, false, false, 52, null
        );
        boolean sneak = wantsSneak && !WalkPathExecutorSolver.wouldFallOffEdge(self, sim, sneakProbe);
        boolean jump = verticalIntent > 0 || (descendInLiquid && sneak && verticalIntent >= 0);
        boolean sprint = self.internalEnabled && (forward > 0 || (inLiquid && (sim.isEnabled() || sneak)));
        return new WalkPathExecutor.Controls(forward, strafe, jump, sneak, sprint);
    }

    private static int resolveVerticalIntent(int countMode, double verticalLead) {
        return switch (countMode) {
            case -1 -> verticalLead < -0.05 ? -1 : 0;
            case 0 -> 0;
            case 1 -> verticalLead > 0.05 ? 1 : 0;
            default -> resolveDefaultVerticalIntent(verticalLead);
        };
    }

    private static int resolveDefaultVerticalIntent(double verticalLead) {
        if (verticalLead > 0.2) {
            return 1;
        }
        return verticalLead < -0.2 ? -1 : 0;
    }

    private static int[] adjustForwardAndStrafe(
        WalkPathExecutor self,
        WalkPathParkour parkour,
        boolean inLiquid,
        double horizDist,
        double deltaY,
        Vec3 steerVec,
        float yawError,
        int verticalIntent,
        int forward,
        int strafe,
        WalkPathExecutor.Controls previousControls
    ) {
        WalkPathModels.Mode mode = parkour.getPrimaryStateValue();
        if (mode == WalkPathModels.Mode.TRACK && self.enabled && !self.walkConfig.getComponent().getWalk().isNoRotations()) {
            boolean closeInLiquid = inLiquid && horizDist < 0.3;
            boolean steepAscent = inLiquid && verticalIntent > 0 && deltaY > 2.0 * horizDist;
            forward = !steepAscent && (!(Math.abs(yawError) <= 70.0F) || closeInLiquid) ? 0 : 1;
            int sideSign = yawError > 0.0F ? -1 : 1;
            boolean keepPreviousStrafe = previousControls.getForward() == 1
                && previousControls.getStrafe() == sideSign
                && Math.abs(yawError) >= 20.0F;
            boolean allowStrafe = forward == 1 && !closeInLiquid && (Math.abs(yawError) >= 30.0F || keepPreviousStrafe);
            strafe = allowStrafe ? sideSign : 0;
        }
        if (mode == WalkPathModels.Mode.COAST
            || (mode == WalkPathModels.Mode.BRAKE && steerVec.horizontalDistanceSqr() < 1.0E-8)) {
            forward = 0;
            strafe = 0;
        }
        if (mode == WalkPathModels.Mode.TRACK && !inLiquid && horizDist < 0.2) {
            forward = 1;
        }
        return new int[]{forward, strafe};
    }

    public static boolean isPlayerAboveNearbyNode(WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx) {
        if (!sim.isEnabled()) {
            return false;
        }
        List<?> items = self.walkConfig.getItems();
        for (int index = idx - 1; index <= idx + 1; index++) {
            KeyNode node = (KeyNode) CollectionsKt.getOrNull(items, index);
            if (node != null
                && sim.getDistanceAlternate() - node.getY() > 0.6
                && node.createPosition().subtract(sim.getPosition()).horizontalDistance() < 1.5) {
                return true;
            }
        }
        return false;
    }

    public static boolean needsCoastStop(WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx) {
        if (!sim.isEnabled() || sim.isStatePrimary()) {
            return false;
        }
        PlayerPhysicsSimulator probe = sim.getPositionPrimary();
        new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null).applyPlayerPhysicsSimulator(probe);
        int currentIndex = idx;
        for (int tick = 0; tick < 12; tick++) {
            if (probe.getSecondaryPosition().horizontalDistanceSqr() < 1.0E-6) {
                return false;
            }
            WalkPathExecutorSolver.stepPhysics(self, probe);
            currentIndex = WalkPathExecutorSolver.advanceNodeIndex(self, probe, currentIndex);
            if (!WalkPathExecutorSolver.isOnTrackAt(self, probe, currentIndex)) {
                return true;
            }
            boolean droppedTooFar = !probe.isEnabled()
                && !probe.isStateAlternate()
                && !probe.isStatePrimary()
                && probe.getDistanceAlternate() < sim.getDistanceAlternate() - 0.6
                && self.secondaryClientClass.waypointAt(currentIndex).y > probe.getDistanceAlternate() + 0.5;
            if (droppedTooFar) {
                return true;
            }
        }
        return false;
    }

    public static boolean canReachHorizontally(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        Vec3 target,
        int ticks,
        boolean groundLaunch
    ) {
        Vec3 delta = target.subtract(sim.getPosition()).multiply(1.0, 0.0, 1.0);
        double horizDist = delta.horizontalDistance();
        if (horizDist < 1.0E-6) {
            return true;
        }
        Vec3 dir = delta.scale(1.0 / horizDist);
        boolean sprinting = sim.isInternalEnabled();
        double speed = sim.getSecondaryPosition().multiply(1.0, 0.0, 1.0).dot(dir)
            + resolveMoveImpulse(sim, groundLaunch, sprinting);
        if (groundLaunch && sprinting) {
            speed += 0.2;
        }
        double airAccel = 0.98 * (sprinting ? 0.026 : 0.02);
        double drag = groundLaunch ? 0.546 : 0.91;
        double covered = 0.0;
        for (int tick = 0; tick < ticks; tick++) {
            covered += speed;
            if (covered >= horizDist) {
                return true;
            }
            speed = speed * drag + airAccel;
            drag = 0.91;
        }
        return false;
    }

    private static double resolveMoveImpulse(PlayerPhysicsSimulator sim, boolean groundLaunch, boolean sprinting) {
        if (groundLaunch) {
            double attr = sprinting ? sim.getDistanceExtended() : sim.getDistance();
            return 0.98 * attr;
        }
        return 0.98 * (sprinting ? 0.026 : 0.02);
    }

    public static WalkPathModels.SecondaryPositionEntry resolveFallLanding(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        int idx,
        Vec3 target,
        boolean jumping
    ) {
        double currentY = sim.getDistanceAlternate();
        double velY = jumping ? sim.getDistanceFallback() : sim.getSecondaryPosition().y;
        boolean clearedTarget = currentY >= target.y;
        for (int tick = 1; tick < 81; tick++) {
            currentY += velY;
            if (currentY >= target.y) {
                clearedTarget = true;
            } else if (velY < 0.0) {
                return buildFallLandingEntry(self, idx, target, tick, clearedTarget, jumping);
            }
            velY = (velY - 0.08) * 0.98;
        }
        return null;
    }

    private static WalkPathModels.SecondaryPositionEntry buildFallLandingEntry(
        WalkPathExecutor self,
        int idx,
        Vec3 target,
        int tick,
        boolean clearedTarget,
        boolean jumping
    ) {
        if (!clearedTarget && jumping) {
            return null;
        }
        boolean isLast = idx == CollectionsKt.getLastIndex(self.walkConfig.getItems());
        double dragWeight = resolveLandingWeight((KeyNode) self.walkConfig.getItems().get(idx), isLast);
        return new WalkPathModels.SecondaryPositionEntry(target, idx, tick, isLast, dragWeight);
    }

    private static double resolveLandingWeight(KeyNode node, boolean isLast) {
        if (node.isClimbable()) {
            return 10.111111111111114;
        }
        return isLast ? 2.2 : 0.0;
    }

    public static boolean isAirborneDropNonSturdy(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        Vec3 offset,
        boolean allowShortHoriz,
        boolean blockFarHoriz
    ) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level.getBlockState(BlockPos.containing(sim.getPosition())).is(Blocks.SCAFFOLDING)) {
            return offset.y < -0.25;
        }
        if (sim.isEnabled() || sim.getSecondaryPosition().y >= 0.0) {
            return false;
        }
        if (offset.horizontalDistance() < 0.5) {
            if (!allowShortHoriz || offset.y < -0.15) {
                return false;
            }
        } else if (blockFarHoriz || Math.abs(offset.y) > 0.3) {
            return false;
        }
        BlockPos supportPos = BlockPos.containing(
            sim.getDistanceSecondary(), sim.getDistanceAlternate() + offset.y - 0.5, sim.getDistanceInternal()
        );
        return !level.getBlockState(supportPos).isFaceSturdy(level, supportPos, Direction.UP);
    }

    public static Pair<Integer, Integer> computeMoveImpulsePair(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        WalkPathModels.SecondaryPositionEntry landing,
        boolean groundLaunch,
        int forward,
        int strafe
    ) {
        if (forward == 0 && strafe == 0) {
            return TuplesKt.to(0, 0);
        }
        double yawRad = Math.toRadians(sim.getFactorAlt());
        double firstDrag = groundLaunch ? 0.546 : 0.91;
        double decay = Math.pow(0.91, landing.getPrimaryCount() - 1);
        double carryover = 1.0 + firstDrag * (1.0 - decay) / 0.08999999999999997 + firstDrag * decay * landing.getDistance();
        boolean sprintForward = sim.isInternalEnabled() && forward > 0;
        double impulse = resolveMoveImpulse(sim, groundLaunch, sprintForward);
        double norm = Math.hypot(forward, strafe);
        Vec3 stepVel = sim.getSecondaryPosition()
            .multiply(1.0, 0.0, 1.0)
            .add(
                (strafe * Math.cos(yawRad) - forward * Math.sin(yawRad)) / norm * impulse,
                0.0,
                (forward * Math.cos(yawRad) + strafe * Math.sin(yawRad)) / norm * impulse
            );
        if (groundLaunch && sprintForward) {
            stepVel = stepVel.add(-Math.sin(yawRad) * 0.2, 0.0, Math.cos(yawRad) * 0.2);
        }
        Vec3 toLanding = landing.getPosition().subtract(sim.getPosition()).multiply(1.0, 0.0, 1.0);
        boolean undershoots = stepVel.scale(carryover).subtract(toLanding).dot(toLanding) <= 0.0
            && toLanding.lengthSqr() > 1.0E-4;
        return undershoots ? TuplesKt.to(forward, strafe) : TuplesKt.to(0, 0);
    }

    public static WalkPathModels.AlternateStateData resolveVerticalArc(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        int idx,
        double targetY,
        boolean jumping
    ) {
        double ceilingFeetY = WalkCandidateWorldSolver.getClearanceTop(
            self, self.secondaryClientClass.waypointAt(idx), sim
        );
        double currentY = sim.getDistanceAlternate();
        double velY = jumping ? sim.getDistanceFallback() : sim.getSecondaryPosition().y;
        boolean cleared = currentY >= targetY;
        double peakY = currentY;
        for (int tick = 1; tick < 81; tick++) {
            currentY += velY;
            if (currentY > ceilingFeetY) {
                currentY = ceilingFeetY;
                velY = 0.0;
            }
            peakY = Math.max(peakY, currentY);
            if (currentY >= targetY) {
                cleared = true;
            } else if (velY < 0.0) {
                return cleared ? new WalkPathModels.AlternateStateData(tick, peakY) : null;
            }
            velY = (velY - 0.08) * 0.98;
        }
        return null;
    }

    public static boolean isAtWaypoint(WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx) {
        KeyNode node = (KeyNode) self.walkConfig.getItems().get(idx);
        boolean supported = sim.isEnabled() || (node.isClimbable() && sim.isStateAlternate());
        if (!supported || sim.isStatePrimary()) {
            return false;
        }
        Vec3 waypoint = self.secondaryClientClass.waypointAt(idx);
        if (node.isClimbable() && sim.isStateAlternate() && !sim.isEnabled()) {
            double halfSpan = 0.5 + sim.getBoundingBox().getXsize() / 2.0;
            return Math.abs(sim.getDistanceSecondary() - waypoint.x) < halfSpan
                && Math.abs(sim.getDistanceInternal() - waypoint.z) < halfSpan
                && Math.abs(sim.getDistanceAlternate() - waypoint.y) <= 1.5;
        }
        BlockPos groundPos = sim.getBlockPos();
        Integer keyX = (Integer) CollectionsKt.getOrNull(node.getKey(), 0);
        int targetX = keyX != null ? keyX : (int) Math.floor(waypoint.x);
        Integer keyZ = (Integer) CollectionsKt.getOrNull(node.getKey(), 2);
        int targetZ = keyZ != null ? keyZ : (int) Math.floor(waypoint.z);
        boolean sameColumn = groundPos != null
            ? groundPos.getX() == targetX && groundPos.getZ() == targetZ
            : (int) Math.floor(sim.getDistanceSecondary()) == targetX
                && (int) Math.floor(sim.getDistanceInternal()) == targetZ;
        return sameColumn && Math.abs(sim.getDistanceAlternate() - waypoint.y) <= 0.3;
    }

    public static List<Integer> resolveHopTicks(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        ParkourJump parkourJump
    ) {
        PlayerPhysicsSimulator probe = sim.getPositionPrimary();
        List<Integer> liftoffTicks = new ArrayList<>();
        for (int tick = 0; tick < 130; tick++) {
            boolean wasOnGround = probe.isEnabled();
            new WalkPathExecutor.Controls(1, wasOnGround, self.internalEnabled).applyPlayerPhysicsSimulator(probe);
            WalkPathExecutorSolver.stepPhysics(self, probe);
            if (wasOnGround && !probe.isEnabled()) {
                liftoffTicks.add(tick);
            }
            double jumpProgress = ((Number) WalkPathExecutorSolver.computeJumpProgress(self, probe, parkourJump).getFirst())
                .doubleValue();
            if (probe.getDistanceAlternate() < sim.getDistanceAlternate() - 0.6 || jumpProgress > 1.0) {
                break;
            }
        }
        Integer[] selected = new Integer[]{
            CollectionsKt.getOrNull(liftoffTicks, parkourJump.getHops()),
            CollectionsKt.lastOrNull(liftoffTicks)
        };
        return CollectionsKt.distinct(CollectionsKt.listOfNotNull(selected));
    }

    public static boolean hasDropTargetInRange(WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx) {
        if (!sim.isEnabled() || sim.isStatePrimary()) {
            return false;
        }
        Vec3 dropTarget = self.secondaryClientClass.computeDropTarget(sim.getPosition(), idx);
        if (dropTarget == null) {
            return false;
        }
        double maxHoriz = Math.max(3.0, PredictiveRoute.COMPANION.estimateMoveSpeed(sim) * 4.0);
        return sim.getDistanceAlternate() > dropTarget.y + 1.25
            && dropTarget.subtract(sim.getPosition()).horizontalDistance() <= maxHoriz;
    }
}
