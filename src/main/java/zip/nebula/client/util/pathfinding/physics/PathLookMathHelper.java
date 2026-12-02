package zip.nebula.client.util.pathfinding.physics;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;
import zip.nebula.client.util.player.MinecraftAccessor;

/** Steering, pitch, climb-facing, swim, and focus-blending helpers for {@link PathLookController}. */
final class PathLookMathHelper {
    private PathLookMathHelper() {
    }

    static MovementInputDriver.Intent computeGroundOrAirLookTarget(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            Vec3 focusOverride,
            boolean verticalAscent,
            PredictiveRoute.GroundProjection groundProjection
    ) {
        double moveSpeed = PredictiveRoute.COMPANION.estimateMoveSpeed(simulator);
        Vec3 immediateDir = resolveImmediateDirection(controller, simulator, nodeIndex, verticalAscent, moveSpeed);
        Float fallbackYaw = immediateDir.horizontalDistanceSqr() < 1.0E-8
                ? null
                : (float) Math.toDegrees(Math.atan2(-immediateDir.x, immediateDir.z));

        double lookAhead = controller.smoothedLookAhead;
        boolean waterAscent = !simulator.isStatePrimary() && controller.spline.requiresWaterAscent(simulator, nodeIndex);
        Integer upcomingIndex = (!simulator.isStatePrimary() && !waterAscent)
                ? controller.spline.findIndexWithinRemainingDistance(simulator.getPosition(), nodeIndex, lookAhead)
                : null;
        Vec3 upcomingOffset = upcomingIndex != null
                ? controller.spline.waypointAt(upcomingIndex).subtract(simulator.getPosition())
                : null;

        Vec3 steeringOffset = resolveSteeringOffset(controller, simulator, nodeIndex, groundProjection, lookAhead);
        boolean sharpTurn = groundProjection != null
                && isSharpGroundTurn(controller, simulator, groundProjection, lookAhead, upcomingOffset, fallbackYaw);

        Vec3 yawVector = (upcomingOffset != null && upcomingOffset.horizontalDistance() >= 0.5)
                ? upcomingOffset
                : steeringOffset;
        float yaw = vectorToYawOrFallback(fallbackYaw, controller, simulator, yawVector);
        yaw = clampLateralDeviationYaw(controller, simulator, nodeIndex, yaw, moveSpeed);
        yaw = applyClimbFacingYaw(
                controller,
                simulator,
                nodeIndex,
                verticalAscent,
                waterAscent,
                steeringOffset,
                upcomingOffset,
                upcomingIndex,
                yaw
        );

        if (focusOverride != null) {
            controller.currentOverrideFocus = focusOverride;
            return blendFocusLookTarget(controller, simulator, nodeIndex, focusOverride, yaw, moveSpeed);
        }

        PathLookController.PitchView pitchView = computeTargetPitch(controller, simulator, nodeIndex, groundProjection);
        MovementInputDriver.Mode mode = resolveMovementMode(controller, pitchView, sharpTurn);
        float horizonTicks = (float) RangesKt.coerceIn(
                (lookAhead * 0.5) / Math.max(0.2, simulator.getSecondaryPosition().horizontalDistance()),
                4.0,
                12.0
        );
        return new MovementInputDriver.Intent(
                yaw,
                (float) pitchView.getPitch(),
                sharpTurn ? 4.0F : 7.0F,
                1.5F,
                sharpTurn ? 1.15F : 1.0F,
                mode,
                horizonTicks
        );
    }

    private static MovementInputDriver.Mode resolveMovementMode(
            PathLookController controller,
            PathLookController.PitchView pitchView,
            boolean sharpTurn
    ) {
        if (controller.airborne && pitchView.isAttending()) {
            return MovementInputDriver.Mode.AIRBORNE;
        }
        return sharpTurn ? MovementInputDriver.Mode.TURN : MovementInputDriver.Mode.TRAVEL;
    }

    private static Vec3 resolveImmediateDirection(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            boolean verticalAscent,
            double moveSpeed
    ) {
        Vec3 toWaypoint = controller.spline.waypointAt(nodeIndex).subtract(simulator.getPosition());
        if (simulator.isStatePrimary()) {
            Vec3 airTarget = controller.spline.computeAirControlTarget(simulator.getPosition(), nodeIndex, moveSpeed);
            return airTarget != null ? airTarget.subtract(simulator.getPosition()) : toWaypoint;
        }
        if (!verticalAscent && nodeIndex < CollectionsKt.getLastIndex(controller.nodes)) {
            return controller.spline.projectPointAlongSegment(simulator.getPosition(), nodeIndex, moveSpeed)
                    .subtract(simulator.getPosition());
        }
        return toWaypoint;
    }

    private static Vec3 resolveSteeringOffset(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            PredictiveRoute.GroundProjection groundProjection,
            double lookAhead
    ) {
        if (groundProjection != null) {
            Float prevYaw = controller.lastLookTarget != null ? controller.lastLookTarget.getYaw() : null;
            return controller.spline.computeGroundSteeringTarget(
                    simulator.getPosition(),
                    groundProjection,
                    lookAhead,
                    prevYaw
            );
        }
        return PredictiveRoute.computeLookaheadTargetDefault(
                controller.spline,
                simulator.getPosition(),
                nodeIndex,
                lookAhead,
                false,
                false,
                24,
                null
        ).subtract(simulator.getPosition());
    }

    private static boolean isSharpGroundTurn(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            PredictiveRoute.GroundProjection groundProjection,
            double lookAhead,
            Vec3 upcomingOffset,
            Float fallbackYaw
    ) {
        if (upcomingOffset != null) {
            return false;
        }
        double trailingDist = groundProjection.getDistance() - lookAhead * 0.25;
        Vec3 behindSeg = groundProjection.getPoint()
                .subtract(PredictiveRoute.pointAtDistanceDefault(controller.spline, trailingDist, null, 2, null));
        Vec3 aheadSeg = PredictiveRoute.pointAtDistanceDefault(
                controller.spline,
                groundProjection.getDistance() + lookAhead,
                null,
                2,
                null
        ).subtract(groundProjection.getPoint());
        if (behindSeg.horizontalDistanceSqr() <= 1.0E-8 || aheadSeg.horizontalDistanceSqr() <= 1.0E-8) {
            return false;
        }
        boolean alreadyTurning = (controller.lastLookTarget != null ? controller.lastLookTarget.getContext() : null)
                == MovementInputDriver.Mode.TURN;
        float threshold = alreadyTurning ? 4.0F : 7.0F;
        float aheadYaw = vectorToYawOrFallback(fallbackYaw, controller, simulator, aheadSeg);
        float behindYaw = vectorToYawOrFallback(fallbackYaw, controller, simulator, behindSeg);
        return Math.abs(Mth.wrapDegrees(aheadYaw - behindYaw)) > threshold;
    }

    private static float clampLateralDeviationYaw(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            float currentYaw,
            double moveSpeed
    ) {
        Vec3 segDir = controller.spline.horizontalSegmentDirection(nodeIndex);
        double lateralDev = controller.spline.lateralDeviationAt(simulator.getPosition(), nodeIndex);
        boolean shouldClamp = (controller.groundedTicks >= 2 || controller.surfaceSwimming)
                && !controller.airborne
                && segDir != null
                && lateralDev > 0.0;
        if (!shouldClamp) {
            return currentYaw;
        }
        float segYaw = (float) Math.toDegrees(Math.atan2(-segDir.x, segDir.z));
        float yawDiff = Mth.wrapDegrees(currentYaw - segYaw);
        double maxCorridor = Math.max(2.0, moveSpeed * 2.0);
        if (Math.abs(yawDiff) > 90.0F && lateralDev < maxCorridor) {
            return currentYaw;
        }
        double factor = smoothstep((maxCorridor - lateralDev) / (maxCorridor - 0.75));
        float limit = 40.0F + 50.0F * (float) factor;
        float referenceDiff = (Math.abs(yawDiff) <= 90.0F || controller.lastLookTarget == null)
                ? yawDiff
                : Mth.wrapDegrees(controller.lastLookTarget.getYaw() - segYaw);
        return segYaw + RangesKt.coerceIn(referenceDiff, -limit, limit);
    }

    private static float applyClimbFacingYaw(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            boolean verticalAscent,
            boolean waterAscent,
            Vec3 steeringOffset,
            Vec3 upcomingOffset,
            Integer upcomingIndex,
            float baseYaw
    ) {
        boolean nearClimb = (verticalAscent && steeringOffset.horizontalDistance() < 0.5)
                || (waterAscent && controller.spline.areNodesUniformlyWalkable(nodeIndex, 2));
        if (nearClimb) {
            Float climbYaw = PathLookController.resolveClimbFacingYawDefault(controller, simulator, null, 2, null);
            if (climbYaw != null) {
                return climbYaw;
            }
            return controller.lastLookTarget != null ? controller.lastLookTarget.getYaw() : simulator.getFactorAlt();
        }
        if (upcomingOffset != null && upcomingIndex != null && upcomingOffset.horizontalDistance() < 0.5) {
            Float climbYaw = resolveClimbFacingYaw(controller, simulator, controller.spline.waypointAt(upcomingIndex));
            return climbYaw != null ? climbYaw : baseYaw;
        }
        return baseYaw;
    }

    static MovementInputDriver.Intent computeSwimLookTarget(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            Vec3 explicitSwimTarget,
            boolean directSwim
    ) {
        double dynamicRange = Math.max(2.0, simulator.getSecondaryPosition().length() * 8.0);
        Vec3 targetPos = explicitSwimTarget != null
                ? explicitSwimTarget
                : controller.spline.computeDirectLookahead(simulator.getPosition(), nodeIndex, dynamicRange);
        Vec3 delta = targetPos.subtract(simulator.getPosition());
        Vec3 steeringVec = (directSwim && delta.horizontalDistance() >= 0.3)
                ? delta
                : controller.spline.computeWaterSteeringTarget(
                        simulator.getPosition().add(simulator.getSecondaryPosition().scale(4.0)),
                        nodeIndex,
                        dynamicRange
                );

        double horizDist = delta.horizontalDistance();
        float yaw = resolveSwimBaseYaw(controller, simulator, steeringVec);
        if (horizDist > Math.max(0.3, 0.36 * Math.abs(delta.y))) {
            float directYaw = (float) Math.toDegrees(Math.atan2(-delta.x, delta.z));
            yaw = directYaw + RangesKt.coerceIn(Mth.wrapDegrees(yaw - directYaw), -45.0F, 45.0F);
        }

        float pitch = RangesKt.coerceIn((float) Math.toDegrees(-Math.atan2(delta.y, horizDist)), -85.0F, 85.0F);
        float urgency = (horizDist < 0.5 && Math.abs(delta.y) > 0.5) ? 1.5F : 1.0F;
        float horizonTicks = (float) RangesKt.coerceIn(
                delta.length() / Math.max(0.2, simulator.getSecondaryPosition().length()),
                4.0,
                8.0
        );
        return new MovementInputDriver.Intent(yaw, pitch, 8.0F, 4.0F, urgency, MovementInputDriver.Mode.SWIM, horizonTicks);
    }

    private static float resolveSwimBaseYaw(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            Vec3 steeringVec
    ) {
        if (steeringVec.horizontalDistanceSqr() >= 1.0E-8) {
            return (float) Math.toDegrees(Math.atan2(-steeringVec.x, steeringVec.z));
        }
        if (controller.lastLookTarget != null) {
            return controller.lastLookTarget.getYaw();
        }
        return simulator.getFactorAlt();
    }

    static MovementInputDriver.Intent blendFocusLookTarget(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            Vec3 focusPos,
            float pathYaw,
            double moveSpeed
    ) {
        MovementInputDriver.Intent rawIntent = MovementInputDriver.Companion.invokeWithDefaults(
                MovementInputDriver.COMPANION,
                simulator,
                focusPos,
                0.0F,
                4,
                null
        );
        Vec3 offset = focusPos.subtract(simulator.getPosition());
        double horizOffset = offset.horizontalDistance();
        if (horizOffset < 0.5 && Math.abs(offset.y) > horizOffset * 3.0) {
            return MovementInputDriver.Intent.copyWithDefaults(
                    rawIntent, pathYaw, 0.0F, 0.0F, 0.0F, 0.0F, null, 0.0F, 0L, false, 510, null
            );
        }

        double speedHorizon = Math.max(2.0, moveSpeed * 4.0);
        Vec3 eyeApprox = simulator.getPosition().add(0.0, simulator.getFactor(), 0.0);
        double eyeDistance = eyeApprox.distanceTo(focusPos);
        double routeBlend = smoothstep(
                2.0 - controller.spline.remainingDistanceFrom(simulator.getPosition(), nodeIndex) / speedHorizon
        );
        double distBlend = smoothstep((6.5 - eyeDistance) / 2.0);
        double blendWeight = Math.max(routeBlend, distBlend);
        if (blendWeight >= 1.0) {
            return rawIntent;
        }

        float maxYawDelta = 45.0F + 135.0F * (float) blendWeight;
        float desiredDelta = Mth.wrapDegrees(rawIntent.getYaw() - pathYaw);
        Float prevDelta = controller.lastLookTarget != null
                ? Mth.wrapDegrees(controller.lastLookTarget.getYaw() - pathYaw)
                : null;
        float unwrappedDelta = (Math.abs(desiredDelta) > 90.0F && prevDelta != null && prevDelta * desiredDelta < 0.0F)
                ? desiredDelta - 360.0F * Math.signum(desiredDelta)
                : desiredDelta;
        float blendedYaw = pathYaw + RangesKt.coerceIn(unwrappedDelta, -maxYawDelta, maxYawDelta);
        return MovementInputDriver.Intent.copyWithDefaults(
                rawIntent, blendedYaw, 0.0F, 0.0F, 0.0F, 0.0F, null, 0.0F, 0L, false, 510, null
        );
    }

    static Float resolveClimbFacingYaw(PathLookController controller, PlayerPhysicsSimulator simulator, Vec3 pos) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return null;
        }
        BlockPos baseBlock = BlockPos.containing(pos);
        List<Direction> climbFaces = findClimbableDirections(level, baseBlock);
        if (climbFaces == null) {
            return null;
        }
        float referenceYaw = controller.lastLookTarget != null
                ? controller.lastLookTarget.getYaw()
                : simulator.getFactorAlt();
        return pickClosestFacingYaw(climbFaces, referenceYaw);
    }

    private static List<Direction> findClimbableDirections(ClientLevel level, BlockPos baseBlock) {
        BlockPos[] candidates = new BlockPos[]{baseBlock, baseBlock.below()};
        for (BlockPos candidate : candidates) {
            BlockState state = level.getBlockState(candidate);
            List<Direction> directions = extractClimbableDirections(state);
            if (directions != null) {
                return directions;
            }
        }
        return null;
    }

    private static List<Direction> extractClimbableDirections(BlockState state) {
        if (state.getBlock() instanceof LadderBlock) {
            Direction facing = state.getValue(LadderBlock.FACING).getOpposite();
            return CollectionsKt.listOf(facing);
        }
        if (state.getBlock() instanceof VineBlock) {
            return collectAttachedVineFaces(state);
        }
        return null;
    }

    private static List<Direction> collectAttachedVineFaces(BlockState state) {
        List<Direction> attached = new ArrayList<>();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (Boolean.TRUE.equals(state.getValue(VineBlock.getPropertyForFace(direction)))) {
                attached.add(direction);
            }
        }
        return attached;
    }

    private static Float pickClosestFacingYaw(List<Direction> directions, float referenceYaw) {
        Iterator<Direction> iterator = directions.iterator();
        if (!iterator.hasNext()) {
            return null;
        }
        float bestYaw = iterator.next().toYRot();
        float bestDiff = Math.abs(Mth.wrapDegrees(bestYaw - referenceYaw));
        while (iterator.hasNext()) {
            float candidateYaw = iterator.next().toYRot();
            float candidateDiff = Math.abs(Mth.wrapDegrees(candidateYaw - referenceYaw));
            if (Float.compare(bestDiff, candidateDiff) > 0) {
                bestYaw = candidateYaw;
                bestDiff = candidateDiff;
            }
        }
        return bestYaw;
    }

    static PathLookController.PitchView computeTargetPitch(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            PredictiveRoute.GroundProjection groundProjection
    ) {
        if (groundProjection == null) {
            return computeUnprojectedPitch(controller, simulator, nodeIndex);
        }
        return computeGroundProjectedPitch(controller, simulator, groundProjection);
    }

    private static PathLookController.PitchView computeUnprojectedPitch(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            int nodeIndex
    ) {
        Vec3 lookahead = PredictiveRoute.computeLookaheadTargetDefault(
                controller.spline,
                simulator.getPosition(),
                nodeIndex,
                6.0,
                false,
                false,
                24,
                null
        );
        double eyeDeltaY = simulator.getDistanceAlternate() + (double) simulator.getFactor() - lookahead.y - controller.eyeHeightBias;
        double rawPitch = RangesKt.coerceIn(Math.toDegrees(Math.atan2(eyeDeltaY, 6.0)), -58.0, 58.0);
        double nextPitch = controller.smoothedPitch != null
                ? controller.smoothedPitch + RangesKt.coerceIn(rawPitch - controller.smoothedPitch, -2.5, 2.5)
                : rawPitch;
        controller.smoothedPitch = nextPitch;
        return new PathLookController.PitchView(nextPitch, false);
    }

    private static PathLookController.PitchView computeGroundProjectedPitch(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            PredictiveRoute.GroundProjection groundProjection
    ) {
        double referenceGroundY = resolveAirborneGroundY(controller, simulator);
        double baselineAngle = Math.toDegrees(Math.atan2(1.62, 20.0));
        DoubleRef maxPitchDelta = new DoubleRef();
        double sampleStartDist = resolveSampleStartDistance(controller, groundProjection);

        controller.spline.forEachSampledSegment(
                groundProjection,
                sampleStartDist,
                20.0,
                controller.ignoredIndices,
                controller.airborneReferenceY,
                (distObj, pointObj, weightObj) -> PathLookController.accumulateMaxPitchDelta(
                        referenceGroundY,
                        baselineAngle,
                        maxPitchDelta,
                        KotlinReflectBridge.unboxDouble(distObj),
                        (Vec3) pointObj,
                        KotlinReflectBridge.unboxDouble(weightObj)
                )
        );

        double targetPitch = computeSlopeBasePitch(controller, groundProjection) + maxPitchDelta.element;
        Pair landingAttention = controller.airborne
                ? computeLandingAttentionPitch(controller, simulator, resolveLandingFocusPoint(controller))
                : null;
        if (landingAttention != null) {
            double landingPitch = ((Number) landingAttention.component1()).doubleValue();
            double landingWeight = ((Number) landingAttention.component2()).doubleValue();
            if (landingPitch > targetPitch) {
                targetPitch += (landingPitch - targetPitch) * landingWeight;
            }
        }

        double nextPitch = controller.smoothedPitch != null
                ? controller.smoothedPitch + RangesKt.coerceIn(targetPitch - controller.smoothedPitch, -0.4, 2.5)
                : targetPitch;
        controller.smoothedPitch = nextPitch;
        return new PathLookController.PitchView(nextPitch, landingAttention != null);
    }

    private static double resolveAirborneGroundY(PathLookController controller, PlayerPhysicsSimulator simulator) {
        if (!controller.airborne) {
            return simulator.getDistanceAlternate();
        }
        return controller.lastGroundY != null ? controller.lastGroundY : simulator.getDistanceAlternate();
    }

    private static double resolveSampleStartDistance(
            PathLookController controller,
            PredictiveRoute.GroundProjection groundProjection
    ) {
        if (!controller.airborne || controller.lastGroundedArcLength == null) {
            return groundProjection.getDistance();
        }
        return Math.min(controller.lastGroundedArcLength, groundProjection.getDistance());
    }

    private static Vec3 resolveLandingFocusPoint(PathLookController controller) {
        if (controller.activeFlight != null && controller.activeFlight.getTouchdown() != null) {
            return controller.activeFlight.getTouchdown();
        }
        return controller.airborneLandingTarget.getPoint();
    }

    private static double computeSlopeBasePitch(
            PathLookController controller,
            PredictiveRoute.GroundProjection groundProjection
    ) {
        double curvature = controller.spline.measureCurvatureAhead(groundProjection, 6.0, controller.airborneReferenceY);
        double slopeBias = Math.signum(curvature) * RangesKt.coerceAtLeast(Math.abs(curvature) - 0.6, 0.0) * 0.6;
        return RangesKt.coerceIn(Math.toDegrees(Math.atan2(1.62 - controller.eyeHeightBias - slopeBias, 6.0)), -30.0, 30.0);
    }

    private static Pair computeLandingAttentionPitch(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            Vec3 landingPoint
    ) {
        double verticalVel = simulator.getSecondaryPosition().y;
        double upwardDamp = verticalVel > 0.0 ? smoothstep(1.0 - verticalVel / 0.08 / 4.0) : 1.0;
        double fallTicks = estimateFallTicks(simulator.getDistanceAlternate() - landingPoint.y, verticalVel);
        double attentionWeight = upwardDamp * smoothstep((fallTicks - 15.0) / 10.0);
        if (attentionWeight <= 0.0) {
            return null;
        }
        double eyeHeightAboveLanding = simulator.getDistanceAlternate() + (double) simulator.getFactor() - landingPoint.y;
        double horizDist = landingPoint.subtract(simulator.getPosition()).horizontalDistance();
        double rawAngle = Math.toDegrees(Math.atan2(eyeHeightAboveLanding, horizDist));
        return TuplesKt.to(RangesKt.coerceAtMost(rawAngle - controller.halfFovDegrees * 0.8, 60.0), attentionWeight);
    }

    private static double estimateFallTicks(double dropDistance, double initialVelY) {
        double fallen = 0.0;
        double velY = initialVelY;
        for (int tick = 1; tick < 81; tick++) {
            fallen -= velY;
            if (fallen >= dropDistance) {
                return tick;
            }
            velY = (velY - 0.08) * 0.98;
        }
        return 80.0;
    }

    static double smoothstep(double x) {
        double clamped = RangesKt.coerceIn(x, 0.0, 1.0);
        return clamped * clamped * (3.0 - 2.0 * clamped);
    }

    static float vectorToYawOrFallback(
            Float primaryFallback,
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            Vec3 direction
    ) {
        if (direction.horizontalDistanceSqr() >= 1.0E-8) {
            return (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
        }
        if (primaryFallback != null) {
            return primaryFallback;
        }
        if (controller.lastLookTarget != null) {
            return controller.lastLookTarget.getYaw();
        }
        return simulator.getFactorAlt();
    }
}
