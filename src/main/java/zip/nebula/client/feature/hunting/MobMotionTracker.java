package zip.nebula.client.feature.hunting;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;

import net.minecraft.world.phys.HitResult;
public final class MobMotionTracker {


    public final LivingEntity entity;

    public final BowWeaponHandler.TargetMotionTracker kinematics;

    public final ArrayDeque fleeSamples;

    public boolean fleeing;

    public int stillTicks;

    public int nonFleeTicks;

    public int teleportCooldownTicks;

    public Vec3 previousPosition;

    public final ArrayDeque recentPositions;

    public Vec3[] cachedKnockbackPath;

    public int lastUpdateTick;

    public boolean elusiveOrMythological;

    public int lastTagCheckTick;

    public MobMotionTracker.MotionState behaviorState;

    public double radialSpeed;


    public MobMotionTracker(LivingEntity entity2) {
        this.entity = entity2;
        this.kinematics = new BowWeaponHandler.TargetMotionTracker(this.entity);
        this.fleeSamples = new ArrayDeque();
        this.recentPositions = new ArrayDeque();
        this.lastUpdateTick = Integer.MIN_VALUE;
        this.lastTagCheckTick = Integer.MIN_VALUE;
        this.behaviorState = MobMotionTracker.MotionState.STILL;
    }

    public final LivingEntity getEntity() {
        return this.entity;
    }

    public final MobMotionTracker.MotionState getBehaviorState() {
        return this.behaviorState;
    }

    public final double getRadialSpeed() {
        return this.radialSpeed;
    }

    public final boolean isHurtOrDead() {
        return this.entity.hurtTime > 0 || !this.entity.isAlive();
    }

    public final double getHorizontalSpeed() {
        return this.kinematics.getEstimatedVelocity().horizontalDistance();
    }

    public final Vec3 getPosition() {
        return this.kinematics.getInterpolatedPos();
    }

    public final void update(int idx, Vec3 vec) {
        String str = null;
        if (idx != this.lastUpdateTick) {
            this.lastUpdateTick = idx;
            this.cachedKnockbackPath = null;
            this.kinematics.update(idx);
            Vec3 interpolatedPos = this.kinematics.getInterpolatedPos();
            boolean flag;
            if (this.previousPosition != null) {
                Vec3 previousPosition2 = this.previousPosition;
                flag = previousPosition2.distanceToSqr(interpolatedPos) > 16.0;
            } else {
                flag = ((0) != 0);
            }
            if (flag) {
                this.teleportCooldownTicks = 10;
                this.fleeSamples.clear();
                this.recentPositions.clear();
                this.fleeing = false;
            } else if (this.teleportCooldownTicks > 0) {
                int teleportCooldownTicks2 = this.teleportCooldownTicks;
                this.teleportCooldownTicks = teleportCooldownTicks2 + -1;
            }
            this.previousPosition = interpolatedPos;
            this.recentPositions.addLast(interpolatedPos);
            while (this.recentPositions.size() > 7) {
                this.recentPositions.removeFirst();
            }
            if (idx - this.lastTagCheckTick >= 40) {
                label223: {
                    this.lastTagCheckTick = idx;
                    ArmorStand armorStand = MobHeadTextureUtil.resolveArmorStandForEntity(this.entity);
                    if (armorStand != null) {
                        Component customName = armorStand.getCustomName();
                        if (customName != null) {
                            str = customName.getString();
                            break label223;
                        }
                    }
                    str = null;
                }
                String text = str;
                this.elusiveOrMythological = text != null && (text.contains(HypixelMobTracker.MobCategory.ELUSIVE.getSymbol()) || text.contains(HypixelMobTracker.MobCategory.MYTHOLOGICAL.getSymbol()));
            }
            Vec3 vec2 = new Vec3(interpolatedPos.x - vec.x, 0.0, interpolatedPos.z - vec.z);
            double count = vec2.length();
            Vec3 estimatedVelocity = this.kinematics.getEstimatedVelocity();
            this.radialSpeed = count < 0.001 ? 0.0 : (estimatedVelocity.x * vec2.x + estimatedVelocity.z * vec2.z) / count;
            boolean matched = this.isHurtOrDead() || !this.kinematics.isFlyingOrNoGravity() && !this.entity.onGround();
            this.fleeSamples.addLast(!matched && this.radialSpeed > 0.07 && this.getHorizontalSpeed() > 0.1);
            while (this.fleeSamples.size() > 10) {
                this.fleeSamples.removeFirst();
            }
            this.stillTicks = this.getHorizontalSpeed() < 0.04 ? this.stillTicks + 1 : 0;
            if (!this.fleeing) {
                Iterable fleeSamples2 = this.fleeSamples;
                if (fleeSamples2 instanceof Collection && ((Collection) fleeSamples2).isEmpty()) {
                    flag = ((0) != 0);
                } else {
                    int index = 0;
                    for (Object item : fleeSamples2) {
                        boolean matched2 = (Boolean) item;
                        if (matched2) {
                            if (++index < 0) {
                                CollectionsKt.throwCountOverflow();
                            }
                        }
                    }
                    flag = ((index) != 0);
                }
                if (((flag) ? 1 : 0) >= (this.elusiveOrMythological ? 3 : 6)) {
                    this.fleeing = true;
                }
            }
            if (!matched) {
                this.nonFleeTicks = this.radialSpeed > 0.07 ? 0 : this.nonFleeTicks + 1;
            }
            if (this.fleeing && (this.stillTicks >= 15 || this.nonFleeTicks >= 8)) {
                this.fleeing = false;
                this.fleeSamples.clear();
            }
            this.behaviorState = this.teleportCooldownTicks > 0 ? MobMotionTracker.MotionState.TELEPORTED : (this.fleeing ? MobMotionTracker.MotionState.FLEEING : (this.kinematics.isFlyingOrNoGravity() && !this.entity.onGround() ? MobMotionTracker.MotionState.HOVERING : (this.radialSpeed < -0.05 ? MobMotionTracker.MotionState.APPROACHING : (this.getHorizontalSpeed() > 0.04 ? MobMotionTracker.MotionState.WANDERING : MobMotionTracker.MotionState.STILL))));
        }
    }

    public final Vec3 predictLinearPosition(double doubleVal) {
        return this.kinematics.predictPosition(doubleVal);
    }

    public final Vec3 predictDampedOffset(double doubleVal) {
        return this.computeDampedDisplacement(doubleVal, 0.85);
    }

    private Vec3 computeDampedDisplacement(double doubleVal, double doubleVal2) {
        if (doubleVal <= 0.0) {
            return Vec3.ZERO;
        } else {
            Vec3 vec = this.kinematics.predictPosition(doubleVal).subtract(this.kinematics.getInterpolatedPos());
            return vec.scale((1.0 - Math.pow(doubleVal2, doubleVal)) / (1.0 - doubleVal2) / doubleVal);
        }
    }

    public final Vec3 predictPosition(double doubleVal) {
        return this.isHurtOrDead() && !this.kinematics.isFlyingOrNoGravity() ? this.kinematics.getInterpolatedPos().add(this.sampleKnockbackSlideOffset(doubleVal)) : (!this.isHurtOrDead() && (!(this.radialSpeed > 0.0) || this.fleeing) ? this.kinematics.predictPosition(doubleVal) : this.kinematics.getInterpolatedPos().add(this.computeDampedDisplacement(doubleVal, 0.65)));
    }

    private Vec3 sampleKnockbackSlideOffset(double doubleVal) {
        Vec3[] cachedKnockbackPath2 = this.cachedKnockbackPath;
        if (this.cachedKnockbackPath == null) {
            Vec3[] vecs = this.simulateKnockbackSlide();
            this.cachedKnockbackPath = vecs;
            cachedKnockbackPath2 = vecs;
        }
        Vec3[] vecs2 = cachedKnockbackPath2;
        int idx = RangesKt.coerceIn((int) doubleVal, 0, vecs2.length - 1);
        int index = RangesKt.coerceAtMost(idx + 1, vecs2.length - 1);
        return vecs2[idx].lerp(vecs2[index], RangesKt.coerceIn(doubleVal - (double) idx, 0.0, 1.0));
    }

    private Vec3[] simulateKnockbackSlide() {
        Level level = this.entity.level();
        Vec3 interpolatedPos = this.kinematics.getInterpolatedPos();
        double value = (double) this.entity.getBbWidth() / 2.0 + 0.05;
        double value2 = 0.0;
        double value3 = 0.0;
        int idx = RangesKt.coerceAtLeast(this.recentPositions.size() - 1, 1);
        Vec3 vec = this.recentPositions.size() < 2 ? Vec3.ZERO : ((Vec3) this.recentPositions.last()).subtract((Vec3) this.recentPositions.first()).scale(0.75 / (double) idx);
        double x = vec.x;
        double z = vec.z;
        int index = this.entity.onGround() ? 0 : this.entity.hurtTime + 1;
        double value4 = 1.5;
        int index2 = 0;
        Vec3[] vecs;
        for (vecs = new Vec3[25]; index2 < 25; index2++) {
            if (index2 > 0) {
                double value5 = index-- > 0 ? 0.91 : 0.546;
                x *= value5;
                z *= value5;
                double value6 = Math.sqrt(x * x + z * z);
                if (value6 > value4) {
                    x *= value4 / value6;
                    z *= value4 / value6;
                }
                double value7 = Math.min(value6, value4);
                value4 -= value7;
                if (value7 > 0.001) {
                    double value8 = (value7 + value) / value7;
                    Vec3 vec2 = new Vec3(interpolatedPos.x + value2, interpolatedPos.y + 0.5, interpolatedPos.z + value3);
                    BlockHitResult blockHitResult = level.clip(new ClipContext(vec2, vec2.add(x * value8, 0.0, z * value8), Block.COLLIDER, Fluid.NONE, this.entity));
                    if (blockHitResult.getType() == HitResult.Type.MISS) {
                        value2 += x;
                        value3 += z;
                    } else {
                        double value9 = Math.max(0.0, blockHitResult.getLocation().distanceTo(vec2) - value) / value7;
                        value2 += x * value9;
                        value3 += z * value9;
                        x = 0.0;
                        z = 0.0;
                    }
                }
            }
            vecs[index2] = new Vec3(value2, 0.0, value3);
        }
        return vecs;
    }

    public final AABB getHitboxAt(Vec3 vec) {
        return this.kinematics.getBoundingBoxAt(vec);
    }

    public final Double estimateInterceptTicks(Vec3 vec, double doubleVal, double doubleVal2) {
        Vec3 interpolatedPos = this.kinematics.getInterpolatedPos();
        Vec3 estimatedVelocity = this.kinematics.getEstimatedVelocity();
        double value = interpolatedPos.x - vec.x;
        double value2 = interpolatedPos.z - vec.z;
        double value3 = value * value + value2 * value2 - doubleVal2 * doubleVal2;
        if (value3 <= 0.0) {
            return 0.0;
        } else {
            double value4 = estimatedVelocity.x * estimatedVelocity.x + estimatedVelocity.z * estimatedVelocity.z - doubleVal * doubleVal;
            double value5 = 2.0 * (value * estimatedVelocity.x + value2 * estimatedVelocity.z - doubleVal * doubleVal2);
            double value6;
            if (Math.abs(value4) < 1.0E-9) {
                if (value5 >= 0.0) {
                    return null;
                }
                value6 = -value3 / value5;
            } else {
                double value7 = value5 * value5 - 4.0 * value4 * value3;
                if (value7 < 0.0) {
                    return null;
                }
                double value8 = (-value5 - Math.sqrt(value7)) / (2.0 * value4);
                double value9 = (-value5 + Math.sqrt(value7)) / (2.0 * value4);
                Double[] doubleVals = new Double[] { value8, value9 };
                Iterable iterable = CollectionsKt.listOf(doubleVals);
                Collection list = new ArrayList();
                for (Object item : iterable) {
                    double value10 = ((Number) item).doubleValue();
                    if (value10 > 0.0) {
                        list.add(item);
                    }
                }
                Object value11 = ((CollectionsKt.minOrNull(((Iterable<Comparable>)((List) list)))));
                if (value11 == null) {
                    return null;
                }
                value6 = ((Double) value11);
            }
            double value12 = value6;
            Double value13 = value12;
            double value14 = value13.doubleValue();
            return value14 <= 40.0 ? value13 : null;
        }
    }


    public static enum MotionState {

        STILL,
        WANDERING,
        APPROACHING,
        FLEEING,
        TELEPORTED,
        HOVERING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
