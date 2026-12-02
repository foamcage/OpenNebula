package zip.nebula.client.util.pathfinding.physics;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;
public final class PathLookController {


    public final List nodes;

    public final PredictiveRoute spline;

    public final Set ignoredIndices;

    public int currentNodeIndex;

    public PredictiveRoute.GroundProjection lastSplineProjection;

    public Double airborneReferenceY;

    public double smoothedLookAhead;

    public double minLookAhead;

    public double maxLookAhead;

    public double speedLookAheadFactor;

    public double eyeHeightBias;

    public double halfFovDegrees;

    public boolean airborne;

    public PredictiveRoute.GroundFocus airborneLandingTarget;

    public Double lastGroundY;

    public boolean surfaceSwimming;

    public PathLookController.Flight activeFlight;

    public Double lastGroundedArcLength;

    public Double smoothedPitch;

    public int groundedTicks;

    public double smoothedSpeed;

    public MovementInputDriver.Intent lastLookTarget;

    public int lockedYawNodeIndex;

    public float lockedYawDegrees;

    public Vec3 lastOverrideFocus;

    public Vec3 currentOverrideFocus;

    public long focusSequenceId;

    @JvmField
    public static final int COMPOSE_STABILITY = 8;

    public PathLookController(List nodes2, PredictiveRoute spline2, Set ignoredIndices2) {
        this.nodes = nodes2;
        this.spline = spline2;
        this.ignoredIndices = ignoredIndices2;
        this.currentNodeIndex = -1;
        this.minLookAhead = 3.0;
        this.maxLookAhead = 25.0;
        this.speedLookAheadFactor = 10.0;
        this.eyeHeightBias = 1.27;
        this.halfFovDegrees = 35.0;
        this.lockedYawNodeIndex = -1;
    }

    public final PathLookController.Flight getActiveFlight() {
        return this.activeFlight;
    }

    public final void setActiveFlight(PathLookController.Flight flight) {
        PathLookController.Flight activeFlight2 = this.activeFlight;
        this.activeFlight = !this.airborne || activeFlight2 == null || flight != null && !(flight.getTouchdown().y > activeFlight2.getTouchdown().y + 1.0) ? flight : activeFlight2;
    }

    public final PathLookController transferToPath(PredictiveRoute predictiveRoute, List list, PlayerPhysicsSimulator playerPhysicsSimulator, Set set) {
        PathLookController pathLookController = new PathLookController(list, predictiveRoute, set);
        if (predictiveRoute == this.spline && list == this.nodes) {
            pathLookController.currentNodeIndex = this.currentNodeIndex;
            pathLookController.lastSplineProjection = this.lastSplineProjection;
            pathLookController.airborneReferenceY = this.airborneReferenceY;
            pathLookController.airborneLandingTarget = this.airborneLandingTarget;
            pathLookController.lastGroundedArcLength = this.lastGroundedArcLength;
            pathLookController.lockedYawNodeIndex = this.lockedYawNodeIndex;
            pathLookController.lockedYawDegrees = this.lockedYawDegrees;
        } else {
            boolean flag;
            if (playerPhysicsSimulator != null) {
                flag = !playerPhysicsSimulator.isEnabled() && !playerPhysicsSimulator.isStatePrimary() && !this.spline.requiresWaterAscent(playerPhysicsSimulator, this.lastSplineProjection != null ? this.lastSplineProjection.getIndex() : RangesKt.coerceAtLeast(this.currentNodeIndex, 0));
            } else {
                flag = this.airborne;
            }
            if (flag) {
                Double value;
                if (playerPhysicsSimulator != null) {
                    value = this.spline.projectOntoGroundRoute(playerPhysicsSimulator.getPosition(), this.lastSplineProjection != null ? this.lastSplineProjection.getIndex() : RangesKt.coerceAtLeast(this.currentNodeIndex, 0), this.lastSplineProjection, this.airborneReferenceY).getPoint().y;
                } else {
                    label81: {
                        if (this.lastSplineProjection != null) {
                            Vec3 point = this.lastSplineProjection.getPoint();
                            if (point != null) {
                                value = point.y;
                                break label81;
                            }
                        }
                        value = this.airborneReferenceY;
                    }
                }
                pathLookController.airborneReferenceY = value;
            }
        }
        pathLookController.smoothedLookAhead = this.smoothedLookAhead;
        pathLookController.minLookAhead = this.minLookAhead;
        pathLookController.maxLookAhead = this.maxLookAhead;
        pathLookController.speedLookAheadFactor = this.speedLookAheadFactor;
        pathLookController.eyeHeightBias = this.eyeHeightBias;
        pathLookController.airborne = this.airborne;
        pathLookController.lastGroundY = this.lastGroundY;
        pathLookController.surfaceSwimming = this.surfaceSwimming;
        pathLookController.activeFlight = this.activeFlight;
        pathLookController.smoothedPitch = this.smoothedPitch;
        pathLookController.groundedTicks = this.groundedTicks;
        pathLookController.smoothedSpeed = this.smoothedSpeed;
        pathLookController.halfFovDegrees = this.halfFovDegrees;
        pathLookController.lastLookTarget = this.lastLookTarget;
        pathLookController.lastOverrideFocus = this.lastOverrideFocus;
        pathLookController.focusSequenceId = this.focusSequenceId + (long) (predictiveRoute == this.spline && list == this.nodes ? 0 : 1);
        return pathLookController;
    }

    public static PathLookController copyWithDefaults(PathLookController pathLookController, PredictiveRoute predictiveRoute, List list, PlayerPhysicsSimulator playerPhysicsSimulator, Set set, int idx, Object obj) {
        if ((idx & 1) != 0) {
            predictiveRoute = pathLookController.spline;
        }
        if ((idx & 2) != 0) {
            list = pathLookController.nodes;
        }
        if ((idx & 4) != 0) {
            playerPhysicsSimulator = null;
        }
        if ((idx & 8) != 0) {
            set = pathLookController.ignoredIndices;
        }
        return pathLookController.transferToPath(predictiveRoute, list, playerPhysicsSimulator, set);
    }

    public final boolean matchesState(PathLookController pathLookController) {
        return this.spline == pathLookController.spline && this.nodes == pathLookController.nodes && this.currentNodeIndex == pathLookController.currentNodeIndex && Objects.equals(this.lastSplineProjection, pathLookController.lastSplineProjection) && Intrinsics.areEqual(this.airborneReferenceY, pathLookController.airborneReferenceY) && this.smoothedLookAhead == pathLookController.smoothedLookAhead && this.minLookAhead == pathLookController.minLookAhead && this.maxLookAhead == pathLookController.maxLookAhead && this.speedLookAheadFactor == pathLookController.speedLookAheadFactor && this.eyeHeightBias == pathLookController.eyeHeightBias && this.halfFovDegrees == pathLookController.halfFovDegrees && this.airborne == pathLookController.airborne && Objects.equals(this.airborneLandingTarget, pathLookController.airborneLandingTarget) && Intrinsics.areEqual(this.lastGroundY, pathLookController.lastGroundY) && this.surfaceSwimming == pathLookController.surfaceSwimming && Objects.equals(this.activeFlight, pathLookController.activeFlight) && Intrinsics.areEqual(this.lastGroundedArcLength, pathLookController.lastGroundedArcLength) && Intrinsics.areEqual(this.smoothedPitch, pathLookController.smoothedPitch) && this.groundedTicks == pathLookController.groundedTicks && this.smoothedSpeed == pathLookController.smoothedSpeed && Objects.equals(this.lastLookTarget, pathLookController.lastLookTarget) && Objects.equals(this.lastOverrideFocus, pathLookController.lastOverrideFocus) && this.focusSequenceId == pathLookController.focusSequenceId && Objects.equals(this.ignoredIndices, pathLookController.ignoredIndices) && this.lockedYawNodeIndex == pathLookController.lockedYawNodeIndex && this.lockedYawDegrees == pathLookController.lockedYawDegrees;
    }

    public final void reset() {
        this.currentNodeIndex = -1;
        this.lastSplineProjection = null;
        this.airborneReferenceY = null;
        this.smoothedLookAhead = 0.0;
        this.airborneLandingTarget = null;
        this.airborne = false;
        this.lastGroundY = null;
        this.surfaceSwimming = false;
        this.activeFlight = null;
        this.lastGroundedArcLength = null;
        this.smoothedPitch = null;
        this.lockedYawNodeIndex = -1;
        this.groundedTicks = 0;
        this.smoothedSpeed = 0.0;
        this.lastLookTarget = null;
        this.lastOverrideFocus = null;
    }

    private void updateSmoothedLookAhead() {
        double value = RangesKt.coerceIn(this.minLookAhead + this.smoothedSpeed * 0.546 * this.speedLookAheadFactor, this.minLookAhead, this.maxLookAhead);
        this.smoothedLookAhead = this.smoothedLookAhead <= 0.0 ? value : this.smoothedLookAhead + RangesKt.coerceIn(value - this.smoothedLookAhead, -0.5, 0.5);
    }

    private void updateMotionState(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
        this.surfaceSwimming = playerPhysicsSimulator.getActiveEnabledComponent() && !playerPhysicsSimulator.isPendingEnabled() && (!playerPhysicsSimulator.isInternalEnabled() || !playerPhysicsSimulator.isStateInternal()) && (this.surfaceSwimming || playerPhysicsSimulator.isEnabled() || this.airborne);
        this.groundedTicks = playerPhysicsSimulator.isEnabled() ? RangesKt.coerceAtMost(this.groundedTicks + 1, 2) : 0;
        double value = PredictiveRoute.COMPANION.estimateMoveSpeed(playerPhysicsSimulator);
        this.smoothedSpeed = (!playerPhysicsSimulator.isEnabled() || this.groundedTicks < 2) && !playerPhysicsSimulator.isStatePrimary() && !this.spline.requiresWaterAscent(playerPhysicsSimulator, idx) ? Math.max(value, this.smoothedSpeed) : Math.max(value, this.smoothedSpeed * 0.85);
        this.updateSmoothedLookAhead();
        if (playerPhysicsSimulator.isEnabled() || this.spline.requiresWaterAscent(playerPhysicsSimulator, idx) || playerPhysicsSimulator.isStatePrimary() && playerPhysicsSimulator.getSecondaryPosition().y > -0.3) {
            if (this.airborne) {
                this.activeFlight = null;
            }
            this.airborne = false;
            this.airborneLandingTarget = null;
            this.lastGroundY = playerPhysicsSimulator.getDistanceAlternate();
        } else if (!this.airborne) {
            this.airborne = true;
            if (this.lastGroundY == null) {
                this.lastGroundY = playerPhysicsSimulator.getDistanceAlternate();
            }
            this.activeFlight = this.activeFlight != null ? PathLookController.Flight.copyWithDefaults(this.activeFlight, null, null, 0.0, 6, null) : null;
        }
        if (playerPhysicsSimulator.isStatePrimary() && !this.surfaceSwimming) {
            this.lastSplineProjection = null;
        }
    }

    public final void lockYawForNode(int lockedYawNodeIndex2, float lockedYawDegrees2) {
        this.lockedYawNodeIndex = lockedYawNodeIndex2;
        this.lockedYawDegrees = lockedYawDegrees2;
    }

    public final Float getLockedYawForNode(int idx) {
        Float lockedYawDegrees2 = this.lockedYawDegrees;
        float amount = lockedYawDegrees2.floatValue();
        return this.lockedYawNodeIndex == idx ? lockedYawDegrees2 : null;
    }

    public final void configureForNode(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, PathfindingEngine.Settings settings) {
        if (playerPhysicsSimulator.isStatePrimary() && !this.surfaceSwimming) {
            this.currentNodeIndex = -1;
        } else {
            this.currentNodeIndex = idx;
            PathRotationSettings rotationSettings = settings.getWalk().getRotationSettings();
            if (rotationSettings == null) {
                rotationSettings = new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false, 127, null);
            }
            PathRotationSettings rotationSettings2 = rotationSettings;
            this.minLookAhead = RangesKt.coerceAtLeast(rotationSettings2.getMinLookAhead(), 2.0);
            this.maxLookAhead = RangesKt.coerceAtLeast(rotationSettings2.getMaxLookAhead(), this.minLookAhead);
            this.speedLookAheadFactor = rotationSettings2.getLookAheadSpeedScale();
            this.eyeHeightBias = RangesKt.coerceIn(rotationSettings2.getHeightOffset() - 0.35, 0.7, 1.8);
            this.halfFovDegrees = (double) MinecraftAccessor.getInstance().gameRenderer.mainCamera().getFov() / 2.0;
        }
    }

    public final MovementInputDriver.Intent computeLookTarget(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, Vec3 vec, boolean flag, Float floatVal, Vec3 vec2, boolean flag2) {
        MovementInputDriver.Intent intent = this.computeRawLookTarget(playerPhysicsSimulator, idx, vec, vec2, flag2, flag);
        Vec3 currentOverrideFocus2 = this.currentOverrideFocus;
        MovementInputDriver.Intent intent2 = currentOverrideFocus2 == null && playerPhysicsSimulator.getActiveEnabledComponent() && !flag && floatVal != null ? MovementInputDriver.Intent.copyWithDefaults(intent, 0.0F, floatVal, 0.0F, 0.0F, 0.0F, null, 0.0F, 0L, false, 509, null) : intent;
        MovementInputDriver.Intent lastLookTarget2 = this.lastLookTarget;
        MovementInputDriver.Intent intent3 = intent2;
        if (currentOverrideFocus2 == null && lastLookTarget2 != null && flag && playerPhysicsSimulator.getActiveEnabledComponent()) {
            double value = this.spline.waypointAt(idx).y - playerPhysicsSimulator.getDistanceAlternate();
            intent3 = MovementInputDriver.Intent.copyWithDefaults(intent2, lastLookTarget2.getYaw(), (float) Math.toDegrees(-Math.atan2(value, Math.max(4.0, this.spline.waypointAt(idx).subtract(playerPhysicsSimulator.getPosition()).horizontalDistance()))), 8.0F, 5.0F, 1.0F, null, 12.0F, 0L, false, 416, null);
        }
        boolean matched = lastLookTarget2 != null && lastLookTarget2.getContext() != MovementInputDriver.Mode.SWIM && intent3.getContext() != MovementInputDriver.Mode.SWIM && currentOverrideFocus2 == null && lastLookTarget2.getContext() == MovementInputDriver.Mode.AIRBORNE != (intent3.getContext() == MovementInputDriver.Mode.AIRBORNE);
        Vec3 lastOverrideFocus2 = this.lastOverrideFocus;
        boolean matched2 = currentOverrideFocus2 == null != (lastOverrideFocus2 == null) || currentOverrideFocus2 != null && lastOverrideFocus2 != null && currentOverrideFocus2.distanceToSqr(lastOverrideFocus2) > 1.0;
        this.lastOverrideFocus = currentOverrideFocus2;
        if (lastLookTarget2 == null || matched || matched2 || Math.abs(Mth.wrapDegrees(intent3.getYaw() - lastLookTarget2.getYaw())) > 35.0F || Math.abs(intent3.getPitch() - lastLookTarget2.getPitch()) > 20.0F) {
            int index = ((int)(this.focusSequenceId++));
        }
        MovementInputDriver.Intent intent4 = MovementInputDriver.Intent.copyWithDefaults(intent3, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, null, 0.0F, this.focusSequenceId, currentOverrideFocus2 == null, 127, null);
        this.lastLookTarget = intent4;
        return intent4;
    }

    private MovementInputDriver.Intent computeRawLookTarget(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, Vec3 vec, Vec3 vec2, boolean flag, boolean flag2) {
        Vec3 vec3 = null;
        Float amount = null;
        this.updateMotionState(playerPhysicsSimulator, idx);
        boolean matched = !playerPhysicsSimulator.isStatePrimary() && (this.spline.requiresWaterAscent(playerPhysicsSimulator, idx) || ((KeyNode) this.nodes.get(idx)).isClimbable());
        PredictiveRoute.GroundProjection groundProjection;
        if ((!playerPhysicsSimulator.isStatePrimary() || this.surfaceSwimming) && !matched) {
            PredictiveRoute.GroundProjection groundProjection2 = this.spline.projectOntoGroundRoute(playerPhysicsSimulator.getPosition(), idx, this.lastSplineProjection, this.airborneReferenceY);
            this.lastSplineProjection = groundProjection2;
            groundProjection = groundProjection2;
        } else {
            groundProjection = null;
        }
        PredictiveRoute.GroundProjection groundProjection3 = groundProjection;
        double smoothedLookAhead2 = this.smoothedLookAhead;
        if (!this.airborne && groundProjection3 != null) {
            this.lastGroundedArcLength = groundProjection3.getDistance();
        }
        if (this.airborne && groundProjection3 != null) {
            if (this.airborneLandingTarget == null) {
                this.airborneLandingTarget = this.spline.computeGroundFocus(groundProjection3, 6.0, this.airborneReferenceY);
            }
            if (groundProjection3.getDistance() > this.airborneLandingTarget.getDistance()) {
                this.airborneLandingTarget = new PredictiveRoute.GroundFocus(groundProjection3.getDistance(), groundProjection3.getPoint());
            }
        }
        this.currentOverrideFocus = null;
        if (!playerPhysicsSimulator.isStatePrimary() || groundProjection3 != null || vec != null && (flag2 || !playerPhysicsSimulator.getActiveEnabledComponent())) {
            double value;
            Vec3 vec4 = this.spline.waypointAt(idx).subtract(playerPhysicsSimulator.getPosition());
            value = PredictiveRoute.COMPANION.estimateMoveSpeed(playerPhysicsSimulator);
            label344: if (playerPhysicsSimulator.isStatePrimary()) {
                Vec3 vec5 = this.spline.computeAirControlTarget(playerPhysicsSimulator.getPosition(), idx, value);
                if (vec5 != null) {
                    vec3 = vec5.subtract(playerPhysicsSimulator.getPosition());
                    if (vec3 != null) {
                        break label344;
                    }
                }
                vec3 = vec4;
            } else {
                vec3 = !matched && idx < CollectionsKt.getLastIndex(this.nodes) ? this.spline.projectPointAlongSegment(playerPhysicsSimulator.getPosition(), idx, value).subtract(playerPhysicsSimulator.getPosition()) : vec4;
            }
            Vec3 vec6 = vec3;
            Float amount2 = vec6.horizontalDistanceSqr() < 1.0E-8 ? null : (float) Math.toDegrees(Math.atan2(-vec6.x, vec6.z));
            double value2 = smoothedLookAhead2 * 0.5;
            boolean matched2 = !playerPhysicsSimulator.isStatePrimary() && this.spline.requiresWaterAscent(playerPhysicsSimulator, idx);
            Integer intVal = !playerPhysicsSimulator.isStatePrimary() && !matched2 ? this.spline.findIndexWithinRemainingDistance(playerPhysicsSimulator.getPosition(), idx, smoothedLookAhead2) : null;
            Vec3 vec7;
            if (intVal != null) {
                int index = intVal.intValue();
                vec7 = this.spline.waypointAt(index).subtract(playerPhysicsSimulator.getPosition());
            } else {
                vec7 = null;
            }
            Vec3 vec8 = vec7;
            Object obj = null;
            boolean matched3 = false;
            if (groundProjection3 != null) {
                obj = this.spline.computeGroundSteeringTarget(playerPhysicsSimulator.getPosition(), groundProjection3, smoothedLookAhead2, this.lastLookTarget != null ? this.lastLookTarget.getYaw() : null);
                Vec3 vec9 = groundProjection3.getPoint().subtract(PredictiveRoute.pointAtDistanceDefault(this.spline, groundProjection3.getDistance() - value2 * 0.5, null, 2, null));
                Vec3 vec10 = PredictiveRoute.pointAtDistanceDefault(this.spline, groundProjection3.getDistance() + smoothedLookAhead2, null, 2, null).subtract(groundProjection3.getPoint());
                float amount3 = (this.lastLookTarget != null ? this.lastLookTarget.getContext() : null) == MovementInputDriver.Mode.TURN ? 4.0F : 7.0F;
                matched3 = vec8 == null && vec9.horizontalDistanceSqr() > 1.0E-8 && vec10.horizontalDistanceSqr() > 1.0E-8 && Math.abs(Mth.wrapDegrees(vectorToYawOrFallback(amount2, this, playerPhysicsSimulator, vec10) - vectorToYawOrFallback(amount2, this, playerPhysicsSimulator, vec9))) > amount3;
            } else {
                obj = PredictiveRoute.computeLookaheadTargetDefault(this.spline, playerPhysicsSimulator.getPosition(), idx, smoothedLookAhead2, false, false, 24, null).subtract(playerPhysicsSimulator.getPosition());
                matched3 = false;
            }
            PathLookController pathLookController;
            PlayerPhysicsSimulator playerPhysicsSimulator2;
            Vec3 vec11;
            label312: {
                amount = amount2;
                pathLookController = this;
                playerPhysicsSimulator2 = playerPhysicsSimulator;
                if (vec8 != null) {
                    boolean matched4 = vec8.horizontalDistance() >= 0.5;
                    amount = amount2;
                    pathLookController = this;
                    playerPhysicsSimulator2 = playerPhysicsSimulator;
                    vec11 = matched4 ? vec8 : null;
                    if ((matched4 ? vec8 : null) != null) {
                        break label312;
                    }
                }
                vec11 = (Vec3) obj;
            }
            float amount4 = vectorToYawOrFallback(amount, pathLookController, playerPhysicsSimulator2, vec11);
            Vec3 vec12 = this.spline.horizontalSegmentDirection(idx);
            double value3 = this.spline.lateralDeviationAt(playerPhysicsSimulator.getPosition(), idx);
            if ((this.groundedTicks >= 2 || this.surfaceSwimming) && !this.airborne && vec12 != null && value3 > 0.0) {
                float amount5 = (float) Math.toDegrees(Math.atan2(-vec12.x, vec12.z));
                float amount6 = Mth.wrapDegrees(amount4 - amount5);
                double value4 = Math.max(2.0, value * 2.0);
                if (Math.abs(amount6) <= 90.0F || value3 >= value4) {
                    double value5 = this.smoothstep((value4 - value3) / (value4 - 0.75));
                    float amount7 = 40.0F + 50.0F * (float) value5;
                    float amount8;
                    if (Math.abs(amount6) <= 90.0F) {
                        amount8 = amount6;
                    } else if (this.lastLookTarget != null) {
                        MovementInputDriver.Intent lastLookTarget2 = this.lastLookTarget;
                        amount8 = Mth.wrapDegrees(lastLookTarget2.getYaw() - amount5);
                    } else {
                        amount8 = amount6;
                    }
                    float amount9 = amount8;
                    amount4 = amount5 + RangesKt.coerceIn(amount9, -amount7, amount7);
                }
            }
            if (matched && ((Vec3)(obj)).horizontalDistance() < 0.5 || matched2 && this.spline.areNodesUniformlyWalkable(idx, 2)) {
                Float amount10 = resolveClimbFacingYawDefault(this, playerPhysicsSimulator, null, 2, null);
                float amount11;
                if (amount10 != null) {
                    amount11 = amount10;
                } else {
                    Float amount12 = this.lastLookTarget != null ? this.lastLookTarget.getYaw() : null;
                    amount11 = amount12 != null ? amount12 : playerPhysicsSimulator.getFactorAlt();
                }
                amount4 = amount11;
            } else if (vec8 != null && intVal != null && vec8.horizontalDistance() < 0.5) {
                Float amount13 = this.resolveClimbFacingYaw(playerPhysicsSimulator, this.spline.waypointAt(intVal));
                amount4 = amount13 != null ? amount13 : amount4;
            }
            if (vec != null) {
                this.currentOverrideFocus = vec;
                return this.blendFocusLookTarget(playerPhysicsSimulator, idx, vec, amount4, value);
            } else {
                PathLookController.PitchView pitchView = this.computeTargetPitch(playerPhysicsSimulator, idx, groundProjection3, matched);
                return new MovementInputDriver.Intent(amount4, (float) pitchView.getPitch(), matched3 ? 4.0F : 7.0F, 1.5F, matched3 ? 1.15F : 1.0F, this.airborne && pitchView.isAttending() ? MovementInputDriver.Mode.AIRBORNE : (matched3 ? MovementInputDriver.Mode.TURN : MovementInputDriver.Mode.TRAVEL), (float) RangesKt.coerceIn(value2 / Math.max(0.2, playerPhysicsSimulator.getSecondaryPosition().horizontalDistance()), 4.0, 12.0));
            }
        } else {
            Vec3 vec13 = vec2;
            if (vec2 == null) {
                vec13 = this.spline.computeDirectLookahead(playerPhysicsSimulator.getPosition(), idx, Math.max(2.0, playerPhysicsSimulator.getSecondaryPosition().length() * 8.0));
            }
            Vec3 vec14 = vec13;
            Vec3 vec15 = vec14.subtract(playerPhysicsSimulator.getPosition());
            Vec3 vec16 = flag && vec15.horizontalDistance() >= 0.3 ? vec15 : this.spline.computeWaterSteeringTarget(playerPhysicsSimulator.getPosition().add(playerPhysicsSimulator.getSecondaryPosition().scale(4.0)), idx, Math.max(2.0, playerPhysicsSimulator.getSecondaryPosition().length() * 8.0));
            double horizDist = vec15.horizontalDistance();
            float amount14 = vec16.horizontalDistanceSqr() < 1.0E-8 ? (this.lastLookTarget != null ? this.lastLookTarget.getYaw() : playerPhysicsSimulator.getFactorAlt()) : (float) Math.toDegrees(Math.atan2(-vec16.x, vec16.z));
            if (horizDist > Math.max(0.3, 0.36 * Math.abs(vec15.y))) {
                float amount15 = (float) Math.toDegrees(Math.atan2(-vec15.x, vec15.z));
                amount14 = amount15 + RangesKt.coerceIn(Mth.wrapDegrees(amount14 - amount15), -45.0F, 45.0F);
            }
            return new MovementInputDriver.Intent(amount14, RangesKt.coerceIn((float) Math.toDegrees(-Math.atan2(vec15.y, horizDist)), -85.0F, 85.0F), 8.0F, 4.0F, horizDist < 0.5 && Math.abs(vec15.y) > 0.5 ? 1.5F : 1.0F, MovementInputDriver.Mode.SWIM, (float) RangesKt.coerceIn(vec15.length() / Math.max(0.2, playerPhysicsSimulator.getSecondaryPosition().length()), 4.0, 8.0));
        }
    }

    private MovementInputDriver.Intent blendFocusLookTarget(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, Vec3 vec, float floatVal, double doubleVal) {
        MovementInputDriver.Intent intent = MovementInputDriver.Companion.invokeWithDefaults(MovementInputDriver.COMPANION, playerPhysicsSimulator, vec, 0.0F, 4, null);
        Vec3 vec2 = vec.subtract(playerPhysicsSimulator.getPosition());
        if (vec2.horizontalDistance() < 0.5 && Math.abs(vec2.y) > vec2.horizontalDistance() * 3.0) {
            return MovementInputDriver.Intent.copyWithDefaults(intent, floatVal, 0.0F, 0.0F, 0.0F, 0.0F, null, 0.0F, 0L, false, 510, null);
        } else {
            double value = Math.max(2.0, doubleVal * 4.0);
            double distance = playerPhysicsSimulator.getPosition().add(0.0, (double) playerPhysicsSimulator.getFactor(), 0.0).distanceTo(vec);
            double value2 = Math.max(this.smoothstep(2.0 - this.spline.remainingDistanceFrom(playerPhysicsSimulator.getPosition(), idx) / value), this.smoothstep((6.5 - distance) / 2.0));
            if (value2 >= 1.0) {
                return intent;
            } else {
                float amount = 45.0F + 135.0F * (float) value2;
                float amount2 = Mth.wrapDegrees(intent.getYaw() - floatVal);
                Float amount3;
                if (this.lastLookTarget != null) {
                    MovementInputDriver.Intent lastLookTarget2 = this.lastLookTarget;
                    amount3 = Mth.wrapDegrees(lastLookTarget2.getYaw() - floatVal);
                } else {
                    amount3 = null;
                }
                Float amount4 = amount3;
                float amount5 = Math.abs(amount2) > 90.0F && amount4 != null && amount4 * amount2 < 0.0F ? amount2 - 360.0F * Math.signum(amount2) : amount2;
                return MovementInputDriver.Intent.copyWithDefaults(intent, floatVal + RangesKt.coerceIn(amount5, -amount, amount), 0.0F, 0.0F, 0.0F, 0.0F, null, 0.0F, 0L, false, 510, null);
            }
        }
    }

    private Float resolveClimbFacingYaw(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
        List list = null;
        Object level = MinecraftAccessor.getLevel();
        if (level == null) {
            return null;
        } else {
            ClientLevel level2 = ((ClientLevel) level);
            BlockPos pos = BlockPos.containing(vec);
            float amount = this.lastLookTarget != null ? this.lastLookTarget.getYaw() : playerPhysicsSimulator.getFactorAlt();
            BlockPos[] posArr = new BlockPos[] { pos, pos.below() };
            BlockPos[] posArr2 = posArr;
            int idx = 0;
            int length = posArr.length;
            list = null;
            for (; idx < length; idx++) {
                BlockPos pos2 = posArr2[idx];
                BlockState blockState = level2.getBlockState(pos2);
                switch ((Object) (blockState.getBlock())) {
                   case LadderBlock _ -> {
                      list = CollectionsKt.listOf(((Direction) blockState.getValue(LadderBlock.FACING)).getOpposite());
                   }
                   case VineBlock _ -> {
                      Iterable HORIZONTAL = Plane.HORIZONTAL;
                      Collection list2 = new ArrayList();
                      for (Object item : HORIZONTAL) {
                          Direction direction = (Direction) item;
                          if ((Boolean) blockState.getValue(VineBlock.getPropertyForFace(direction))) {
                              list2.add(item);
                          }
                      }
                      list = (List) list2;
                   }
                   case null, default -> {}
                }
                if (list != null) {
                    break;
                }
            }
            if (list == null) {
                return null;
            }
            List list3 = list;
            Iterable iterable = list3;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item2 : iterable) {
                Direction direction2 = (Direction) item2;
                list4.add(direction2.toYRot());
            }
            iterable = (List) list4;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
                level = null;
            } else {
                Object obj = it.next();
                if (!it.hasNext()) {
                    level = obj;
                } else {
                    float amount2 = ((Number) obj).floatValue();
                    float amount3 = Math.abs(Mth.wrapDegrees(amount2 - amount));
                    do {
                        Object item3 = it.next();
                        float amount4 = ((Number) item3).floatValue();
                        amount4 = Math.abs(Mth.wrapDegrees(amount4 - amount));
                        if (Float.compare(amount3, amount4) > 0) {
                            obj = item3;
                            amount3 = amount4;
                        }
                    } while (it.hasNext());
                    level = obj;
                }
            }
            return (java.lang.Float)(level);
        }
    }

    public static Float resolveClimbFacingYawDefault(PathLookController pathLookController, PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, int idx, Object obj) {
        if ((idx & 2) != 0) {
            vec = playerPhysicsSimulator.getPosition();
        }
        return pathLookController.resolveClimbFacingYaw(playerPhysicsSimulator, vec);
    }

    private PathLookController.PitchView computeTargetPitch(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, PredictiveRoute.GroundProjection groundProjection, boolean flag) {
        Object obj = null;
        if (groundProjection == null) {
            Vec3 vec2 = PredictiveRoute.computeLookaheadTargetDefault(this.spline, playerPhysicsSimulator.getPosition(), idx, 6.0, false, false, 24, null);
            double value = RangesKt.coerceIn(Math.toDegrees(Math.atan2(playerPhysicsSimulator.getDistanceAlternate() + (double) playerPhysicsSimulator.getFactor() - vec2.y - this.eyeHeightBias, 6.0)), -58.0, 58.0);
            double value2;
            if (this.smoothedPitch != null) {
                double value3 = this.smoothedPitch.doubleValue();
                value2 = value3 + RangesKt.coerceIn(value - value3, -2.5, 2.5);
            } else {
                value2 = value;
            }
            double value4 = value2;
            this.smoothedPitch = value4;
            return new PathLookController.PitchView(value4, false);
        } else {
            double value5 = this.airborne ? (this.lastGroundY != null ? this.lastGroundY : playerPhysicsSimulator.getDistanceAlternate()) : playerPhysicsSimulator.getDistanceAlternate();
            double value6 = Math.toDegrees(Math.atan2(1.62, 20.0));
            DoubleRef doubleRef = new DoubleRef();
            PredictiveRoute spline2 = this.spline;
            double value7;
            if (this.airborne) {
                double value8 = this.lastGroundedArcLength != null ? this.lastGroundedArcLength : groundProjection.getDistance();
                double distance = groundProjection.getDistance();
                value7 = Math.min(value8, distance);
            } else {
                value7 = groundProjection.getDistance();
            }
            spline2.forEachSampledSegment(groundProjection, value7, 20.0, this.ignoredIndices, this.airborneReferenceY, ((kotlin.jvm.functions.Function3) (number, vec, number2) -> PathLookController.accumulateMaxPitchDelta(value5, value6, doubleRef, KotlinReflectBridge.unboxDouble(number), (Vec3) vec, KotlinReflectBridge.unboxDouble(number2))));
            double value9 = 0.0;
            value9 = this.computeSlopeBasePitch(groundProjection) + doubleRef.element;
            Pair pair;
            if (this.airborne) {
                label71: {
                    if (this.activeFlight != null) {
                        obj = this.activeFlight.getTouchdown();
                        if (obj != null) {
                            break label71;
                        }
                    }
                    obj = this.airborneLandingTarget.getPoint();
                }
                pair = this.computeLandingAttentionPitch(playerPhysicsSimulator, ((Vec3)(obj)));
            } else {
                pair = null;
            }
            Pair pair2 = pair;
            if (pair2 != null) {
                double value10 = ((Number) pair2.component1()).doubleValue();
                double value11 = ((Number) pair2.component2()).doubleValue();
                if (value10 > value9) {
                    value9 += (value10 - value9) * value11;
                }
            }
            double value12;
            if (this.smoothedPitch != null) {
                double value13 = this.smoothedPitch.doubleValue();
                value12 = value13 + RangesKt.coerceIn(value9 - value13, -0.4, 2.5);
            } else {
                value12 = value9;
            }
            double value14 = value12;
            this.smoothedPitch = value14;
            return new PathLookController.PitchView(value14, pair2 != null);
        }
    }

    private double computeSlopeBasePitch(PredictiveRoute.GroundProjection groundProjection) {
        double value = this.spline.measureCurvatureAhead(groundProjection, 6.0, this.airborneReferenceY);
        double value2 = Math.signum(value) * RangesKt.coerceAtLeast(Math.abs(value) - 0.6, 0.0) * 0.6;
        return RangesKt.coerceIn(Math.toDegrees(Math.atan2(1.62 - this.eyeHeightBias - value2, 6.0)), -30.0, 30.0);
    }

    private Pair computeLandingAttentionPitch(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
        double y = playerPhysicsSimulator.getSecondaryPosition().y;
        double value = y > 0.0 ? this.smoothstep(1.0 - y / 0.08 / 4.0) : 1.0;
        double value2 = value * this.smoothstep((this.estimateFallTicks(playerPhysicsSimulator.getDistanceAlternate() - vec.y, y) - 15.0) / 10.0);
        if (value2 <= 0.0) {
            return null;
        } else {
            double value3 = Math.toDegrees(Math.atan2(playerPhysicsSimulator.getDistanceAlternate() + (double) playerPhysicsSimulator.getFactor() - vec.y, vec.subtract(playerPhysicsSimulator.getPosition()).horizontalDistance()));
            return TuplesKt.to(RangesKt.coerceAtMost(value3 - this.halfFovDegrees * 0.8, 60.0), value2);
        }
    }

    private double estimateFallTicks(double doubleVal, double doubleVal2) {
        double value = 0.0;
        double value2 = doubleVal2;
        for (int i = 1; i < 81; i++) {
            value -= value2;
            if (value >= doubleVal) {
                return (double) i;
            }
            value2 = (value2 - 0.08) * 0.98;
        }
        return 80.0;
    }

    private double smoothstep(double doubleVal) {
        double value = RangesKt.coerceIn(doubleVal, 0.0, 1.0);
        return value * value * (3.0 - 2.0 * value);
    }

    private static final float vectorToYawOrFallback(Float floatVal, PathLookController pathLookController, PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
        float amount;
        if (vec.horizontalDistanceSqr() < 1.0E-8) {
            if (floatVal != null) {
                amount = floatVal;
            } else {
                Float amount2 = pathLookController.lastLookTarget != null ? pathLookController.lastLookTarget.getYaw() : null;
                amount = amount2 != null ? amount2 : playerPhysicsSimulator.getFactorAlt();
            }
        } else {
            amount = (float) Math.toDegrees(Math.atan2(-vec.x, vec.z));
        }
        return amount;
    }

    public static final Unit accumulateMaxPitchDelta(double doubleVal, double doubleVal2, DoubleRef doubleRef, double doubleVal3, Vec3 vec, double doubleVal4) {
        double value = 1.62 - 0.25 * (vec.y - doubleVal);
        double value2 = doubleVal4 * (Math.toDegrees(Math.atan2(value, RangesKt.coerceIn(doubleVal3, 4.8, 20.0))) - doubleVal2);
        if (Math.abs(value2) > Math.abs(doubleRef.element)) {
            doubleRef.element = value2;
        }
        return Unit.INSTANCE;
    }


    public static final class Flight {

        public final Vec3 takeoff;

        public final Vec3 touchdown;

        public final double liftoff;


        public Flight(Vec3 takeoff2, Vec3 touchdown2, double liftoff2) {
            this.takeoff = takeoff2;
            this.touchdown = touchdown2;
            this.liftoff = liftoff2;
        }

        public final Vec3 getTakeoff() {
            return this.takeoff;
        }

        public final Vec3 getTouchdown() {
            return this.touchdown;
        }

        public final PathLookController.Flight copy(Vec3 vec, Vec3 vec2, double doubleVal) {
            return new PathLookController.Flight(vec, vec2, doubleVal);
        }

        public static PathLookController.Flight copyWithDefaults(PathLookController.Flight flight, Vec3 vec, Vec3 vec2, double doubleVal, int idx, Object obj) {
            if ((idx & 1) != 0) {
                vec = flight.takeoff;
            }
            if ((idx & 2) != 0) {
                vec2 = flight.touchdown;
            }
            if ((idx & 4) != 0) {
                doubleVal = flight.liftoff;
            }
            return flight.copy(vec, vec2, doubleVal);
        }

        @Override
        public String toString() {
            double liftoff2 = this.liftoff;
            Vec3 touchdown2 = this.touchdown;
            Vec3 takeoff2 = this.takeoff;
            return "Flight(takeoff=" + takeoff2 + ", touchdown=" + touchdown2 + ", liftoff=" + liftoff2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.takeoff == null ? 0 : this.takeoff.hashCode();
            idx = idx * 31 + this.touchdown.hashCode();
            return idx * 31 + Double.hashCode(this.liftoff);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof PathLookController.Flight)) {
                return false;
            } else {
                PathLookController.Flight flight = (PathLookController.Flight) other;
                if (!Objects.equals(this.takeoff, flight.takeoff)) {
                    return false;
                } else {
                    return (Objects.equals(this.touchdown, flight.touchdown)) && (Double.compare(this.liftoff, flight.liftoff) == 0);
                }
            }
        }
    }

    public static final class PitchView {

        public final double pitch;

        public final boolean attending;

        public PitchView(double pitch2, boolean attending2) {
            this.pitch = pitch2;
            this.attending = attending2;
        }

        public final double getPitch() {
            return this.pitch;
        }

        public final boolean isAttending() {
            return this.attending;
        }

        @Override
        public String toString() {
            boolean attending2 = this.attending;
            double pitch2 = this.pitch;
            return "View(pitch=" + pitch2 + ", attending=" + attending2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = Double.hashCode(this.pitch);
            return idx * 31 + Boolean.hashCode(this.attending);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof PathLookController.PitchView)) {
                return false;
            } else {
                PathLookController.PitchView pitchView = (PathLookController.PitchView) other;
                return !(Double.compare(this.pitch, pitchView.pitch) != 0) && (this.attending == pitchView.attending);
            }
        }
    }
}
