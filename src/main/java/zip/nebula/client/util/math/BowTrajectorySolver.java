package zip.nebula.client.util.math;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.dungeonutils.m7.ArrowSolution;
import zip.nebula.client.feature.dungeonutils.m7.ArrowTrajectorySolver;
import zip.nebula.client.feature.dungeonutils.m7.ArrowVector;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
public final class BowTrajectorySolver {

    public static final BowTrajectorySolver INSTANCE = new BowTrajectorySolver();

    public final double margin(int idx) {
        return RangesKt.coerceIn((double) (idx - 2) / 20.0, 0.0, 0.3);
    }

    public final Vec3 arrowSpawnOrigin(Vec3 vec) {
        return vec.subtract(0.0, 0.1, 0.0);
    }

    public static Vec3 arrowSpawnOriginDefault(BowTrajectorySolver bowTrajectorySolver, Vec3 vec, int idx, Object obj) {
        if ((idx & 1) != 0) {
            vec = MinecraftAccessor.getPlayer().getEyePosition();
        }
        return bowTrajectorySolver.arrowSpawnOrigin(vec);
    }

    public final Vec3 initialVelocity(Rotation rotation, double doubleVal) {
        return rotation.getPosition().scale(doubleVal);
    }

    public final Vec3 simulatePosition(Vec3 vec, Vec3 vec2, int idx) {
        Vec3 vec3 = null;
        vec3 = vec;
        Object obj = null;
        obj = vec2;
        for (int i = 0; i < idx; i++) {
            vec3 = vec3.add((Vec3) obj);
            obj = ((Vec3) obj).scale(0.99).subtract(0.0, 0.05, 0.0);
        }
        return vec3;
    }

    public final Vec3 simulateUnobstructedPosition(Vec3 vec, Vec3 vec2, int idx) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return null;
        } else {
            ClientLevel level2 = level;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return null;
            } else {
                LocalPlayer player2 = player;
                Vec3 vec3 = null;
                vec3 = vec;
                Object obj = null;
                obj = vec2;
                for (int i = 0; i < idx; i++) {
                    Vec3 vec4 = vec3.add((Vec3) obj);
                    if (INSTANCE.clipBlock(level2, player2, vec3, vec4) != null) {
                        return null;
                    }
                    vec3 = vec4;
                    obj = ((Vec3) obj).scale(0.99).subtract(0.0, 0.05, 0.0);
                }
                return vec3;
            }
        }
    }

    public final BowTrajectorySolver.TrajectoryImpact traceMovingTarget(Vec3 vec, Vec3 vec2, Function1 callback, int idx) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return null;
        } else {
            ClientLevel level2 = level;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return null;
            } else {
                LocalPlayer player2 = player;
                Vec3 vec3 = vec;
                Vec3 vec4 = vec2;
                double value = ((AABB) callback.invoke(1)).getCenter().subtract(vec).horizontalDistance() + 2.0;
                int index = 1;
                for (; index <= idx; index++) {
                        Vec3 vec5;
                        BlockHitResult blockHitResult;
                        Level level3;
                        Entity entity;
                        AABB bounds;
                        Vec3 vec6;
                        label43: {
                            vec5 = vec3.add(vec4);
                            blockHitResult = this.clipBlock(level2, player2, vec3, vec5);
                            level3 = level2;
                            entity = player2;
                            bounds = (AABB) callback.invoke(index);
                            if (blockHitResult != null) {
                                vec6 = blockHitResult.getLocation();
                                if (vec6 != null) {
                                    break label43;
                                }
                            }
                            vec6 = vec5;
                        }
                        Vec3 vec7 = this.clipTargetBox(level3, entity, bounds, vec3, vec6, this.margin(index));
                        if (vec7 != null) {
                            return new BowTrajectorySolver.TrajectoryImpact(vec7, vec3, true, index);
                        }
                        if (blockHitResult != null) {
                            return new BowTrajectorySolver.TrajectoryImpact(blockHitResult.getLocation(), vec3, false, index);
                        }
                        vec3 = vec5;
                        vec4 = vec4.scale(0.99).subtract(0.0, 0.05, 0.0);
                        if (vec5.subtract(vec).horizontalDistance() > value) {
                            return null;
                        }
                                        }
                return null;
            }
        }
    }

    public static BowTrajectorySolver.TrajectoryImpact traceMovingTargetDefault(BowTrajectorySolver bowTrajectorySolver, Vec3 vec, Vec3 vec2, Function1 callback, int idx, int index, Object obj) {
        if ((index & 8) != 0) {
            idx = 60;
        }
        return bowTrajectorySolver.traceMovingTarget(vec, vec2, callback, idx);
    }

    public final BowTrajectorySolver.MultiTargetHit traceMultipleTargets(Vec3 vec, Vec3 vec2, List list, int idx, Function1 callback, Function1 callback2) {
        Vec3 vec3 = null;
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return null;
        } else {
            ClientLevel level2 = level;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return null;
            } else {
                LocalPlayer player2 = player;
                Vec3 vec4 = null;
                vec4 = vec;
                Vec3 vec5 = vec2;
                int index = 1;
                for (; index <= idx; index++) {
                        Vec3 vec6;
                        BlockHitResult blockHitResult;
                        label70: {
                            vec6 = vec4.add(vec5);
                            blockHitResult = this.clipBlock(level2, player2, vec4, vec6);
                            if (blockHitResult != null) {
                                vec3 = blockHitResult.getLocation();
                                if (vec3 != null) {
                                    break label70;
                                }
                            }
                            vec3 = vec6;
                        }
                        Vec3 vec7 = vec3;
                        BowTrajectorySolver.MultiTargetHit multiTargetHit = null;
                        double value = 0.0;
                        value = Double.MAX_VALUE;
                        Iterable iterable = list;
                        int index2 = 0;
                        for (Object item : iterable) {
                            int index3 = index2++;
                            if (index3 < 0) {
                                CollectionsKt.throwIndexOverflow();
                            }
                            AABB bounds = (AABB) item;
                            Vec3 vec8 = INSTANCE.clipTargetBox(level2, player2, bounds, vec4, vec7, ((Number) callback2.invoke(index)).doubleValue());
                            if (vec8 != null) {
                                Vec3 vec9 = vec8;
                                double distSq = vec4.distanceToSqr(bounds.getBottomCenter());
                                if (distSq < value) {
                                    value = distSq;
                                    multiTargetHit = new BowTrajectorySolver.MultiTargetHit(vec9, index, null, index3);
                                }
                            }
                        }
                        if (multiTargetHit != null) {
                            return multiTargetHit;
                        }
                        if (blockHitResult != null) {
                            return new BowTrajectorySolver.MultiTargetHit(blockHitResult.getLocation(), index, blockHitResult.getBlockPos(), -1);
                        }
                        vec4 = vec6;
                        if (!(Boolean) callback.invoke(vec6)) {
                            return null;
                        }
                        vec5 = vec5.scale(0.99).subtract(0.0, 0.05, 0.0);
                                        }
                return null;
            }
        }
    }

    public static BowTrajectorySolver.MultiTargetHit traceMultipleTargetsDefault(BowTrajectorySolver bowTrajectorySolver, Vec3 vec, Vec3 vec2, List list, int idx, Function1 callback, Function1 callback2, int index, Object obj) {
        if ((index & 8) != 0) {
            idx = 100;
        }
        if ((index & 32) != 0) {
            callback2 = ((kotlin.jvm.functions.Function1) (_a0) -> ((BowTrajectorySolver) (bowTrajectorySolver)).margin(KotlinReflectBridge.unboxInt(_a0)));
        }
        return bowTrajectorySolver.traceMultipleTargets(vec, vec2, list, idx, callback, callback2);
    }

    private BlockHitResult clipBlock(Level level, Entity entity, Vec3 vec, Vec3 vec2) {
        BlockHitResult blockHitResult = level.clip(new ClipContext(vec, vec2, Block.COLLIDER, Fluid.NONE, entity));
        return blockHitResult.getType() != HitResult.Type.MISS ? blockHitResult : null;
    }

    private Vec3 clipTargetBox(Level level, Entity entity, AABB bounds, Vec3 vec, Vec3 vec2, double doubleVal) {
        Vec3 vec3 = (Vec3) bounds.clip(vec, vec2).orElse(null);
        if (vec3 != null) {
            return vec3;
        } else if (doubleVal <= 0.0) {
            return null;
        } else {
            Vec3 vec4 = (Vec3) bounds.inflate(doubleVal).clip(vec, vec2).orElse(null);
            if (vec4 == null) {
                return null;
            } else {
                label23: {
                    vec3 = vec4;
                    BlockHitResult blockHitResult = this.clipBlock(level, entity, vec3, bounds.getCenter());
                    if (blockHitResult != null) {
                        vec4 = blockHitResult.getLocation();
                        if (vec4 != null) {
                            break label23;
                        }
                    }
                    vec4 = bounds.getCenter();
                }
                Vec3 vec5 = vec4;
                return (Vec3) bounds.clip(vec3, vec5).orElse(null);
            }
        }
    }

    public final BowTrajectorySolver.AimSolution solveLeadingAim(Vec3 vec, double doubleVal, Function1 callback) {
        double value = ((Vec3) callback.invoke(0.0)).distanceTo(vec) / doubleVal;
        ArrowVector arrowVector = null;
        for (int i = 0; i < 4; i++) {
            Vec3 vec2 = (Vec3) callback.invoke(value);
            ArrowSolution arrowSolution = ArrowTrajectorySolver.INSTANCE.resolveArrowSolution(new ArrowVector(vec.x, vec.y, vec.z), new ArrowVector(vec2.x, vec2.y, vec2.z), doubleVal);
            if (arrowSolution == null) {
                return null;
            }
            ArrowSolution arrowSolution2 = arrowSolution;
            boolean flag = Math.abs(arrowSolution2.getFlightTicks() - value) < 0.01;
            arrowVector = arrowSolution2.getVelocity();
            value = arrowSolution2.getFlightTicks();
            if (flag) {
                break;
            }
        }
        if (arrowVector == null) {
            return null;
        } else {
            Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(vec.add(arrowVector.getX(), arrowVector.getY(), arrowVector.getZ()), vec);
            return new BowTrajectorySolver.AimSolution(rotation, new Vec3(arrowVector.getX(), arrowVector.getY(), arrowVector.getZ()), value);
        }
    }

    public static final class MultiTargetHit {

        public final Vec3 hitPoint;

        public final int tick;

        public final BlockPos hitBlock;

        public final int targetIndex;

        public static final int STABILITY = 8;

        public MultiTargetHit(Vec3 hitPoint2, int tick2, BlockPos hitBlock2, int targetIndex2) {
            this.hitPoint = hitPoint2;
            this.tick = tick2;
            this.hitBlock = hitBlock2;
            this.targetIndex = targetIndex2;
        }

        public final BlockPos getHitBlock() {
            return this.hitBlock;
        }

        public final int getTargetIndex() {
            return this.targetIndex;
        }
    }


    public static final class AimSolution {

        public final Rotation rotation;

        public final Vec3 velocity;

        public final double flightTicks;

        @JvmField
        public static final int STABILITY = 8;

        public AimSolution(Rotation rotation2, Vec3 velocity2, double flightTicks2) {
            this.rotation = rotation2;
            this.velocity = velocity2;
            this.flightTicks = flightTicks2;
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

        public final Vec3 hitPoint;

        public final Vec3 previousPoint;

        public final boolean hitTarget;

        public final int tick;

        @JvmField
        public static final int STABILITY = 8;

        public TrajectoryImpact(Vec3 hitPoint2, Vec3 previousPoint2, boolean hitTarget2, int tick2) {
            this.hitPoint = hitPoint2;
            this.previousPoint = previousPoint2;
            this.hitTarget = hitTarget2;
            this.tick = tick2;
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
