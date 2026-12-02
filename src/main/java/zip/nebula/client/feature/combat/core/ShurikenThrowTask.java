package zip.nebula.client.feature.combat.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import java.util.Iterator;
import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
public final class ShurikenThrowTask {

    public static final ShurikenThrowTask INSTANCE = new ShurikenThrowTask();

    public static BowWeaponHandler.TargetMotionTracker component;

    public static RotationHandle rotationHandle;

    public static Entity entity;

    public static boolean active;

    public static boolean currentActive;

    public static boolean primaryActive;

    private boolean canLivingEntity(LivingEntity livingEntity, AimSettings aimSettings, String str) {
        LocalPlayer player;
        BowWeaponHandler.TargetMotionTracker targetMotionTracker;
        label155: {
            player = MinecraftAccessor.getPlayer();
            if (component != null) {
                BowWeaponHandler.TargetMotionTracker targetMotionTracker2 = component;
                targetMotionTracker = targetMotionTracker2.getEntity() == livingEntity ? targetMotionTracker2 : null;
                if (targetMotionTracker != null) {
                    break label155;
                }
            }
            BowWeaponHandler.TargetMotionTracker targetMotionTracker3 = new BowWeaponHandler.TargetMotionTracker(livingEntity);
            component = targetMotionTracker3;
            currentActive = false;
            targetMotionTracker = targetMotionTracker3;
        }
        BowWeaponHandler.TargetMotionTracker targetMotionTracker4 = targetMotionTracker;
        targetMotionTracker4.update(player.tickCount);
        if (livingEntity.getY() - MobHeadTextureUtil.transformVec(livingEntity.position()).y <= 0.1) {
            currentActive = true;
        }
        Vec3 vec = MobHeadTextureUtil.resolveVecForPlayer(player).add(0.0, MobHeadTextureUtil.resolveDistanceForPlayerPrimary(player), 0.0);
        boolean flag = this.resolveBounds(targetMotionTracker4.getBoundingBoxAt(targetMotionTracker4.getInterpolatedPos()), vec) <= 1.5;
        double value = this.resolveComponent(targetMotionTracker4, vec);
        boolean matched = flag || (targetMotionTracker4.getEstimatedVelocity().length() + targetMotionTracker4.getVelocityJitter()) * value <= 0.3;
        double value2 = !matched && !(targetMotionTracker4.getVelocityJitter() > 0.0) ? value : 0.0;
        AABB boundingBoxAt = targetMotionTracker4.getBoundingBoxAt(targetMotionTracker4.predictPosition(value2));
        if (aimSettings != null) {
            rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(boundingBoxAt.getCenter()), aimSettings, false, 4, null);
        }
        if (matched || !(targetMotionTracker4.getVelocityJitter() > 0.0)) {
            active = false;
            if (flag || currentActive || targetMotionTracker4.isFlyingOrNoGravity()) {
                primaryActive = false;
                if (str == null || Objects.equals(SkyBlockItemUtils.resolveText(player.getMainHandItem()), "FAKE_SHURIKEN") && !HotbarSwapManager.INSTANCE.isState() && !player.isUsingItem()) {
                    if (RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, player.getEyePosition(), Rotation.COMPANION.getRotationSecondary(), 0.0, 0.0, null, false, false, null, 252, null).getType() == HitResult.Type.BLOCK) {
                        return false;
                    } else {
                        Rotation rotation = Rotation.COMPANION.resolveRotation(player);
                        double value3;
                        if (boundingBoxAt.contains(vec)) {
                            value3 = 0.0;
                        } else {
                            Vec3 vec2 = (Vec3) boundingBoxAt.clip(vec, vec.add(rotation.getPosition().scale(25.0))).orElse(null);
                            if (vec2 == null) {
                                return false;
                            }
                            value3 = vec2.distanceTo(vec);
                        }
                        double value4 = value3;
                        if (value4 > 0.0 && this.canPosition(vec, rotation, value4, livingEntity, str)) {
                            return false;
                        } else if (str == null) {
                            return true;
                        } else {
                            InputController.INSTANCE.rightClick();
                            double value5 = NebulaRuntime.computeDistance(value4, 1);
                            double value6 = NebulaRuntime.computeDistance(value2, 1);
                            double value7 = value5;
                            NebulaChatLogger.logText(str, "Threw a shuriken at " + value7 + " blocks, leading by " + value6 + " ticks");
                            this.updateShurikenThrow();
                            return true;
                        }
                    }
                } else {
                    return false;
                }
            } else if (str == null) {
                return false;
            } else {
                if (!primaryActive) {
                    NebulaChatLogger.logText(str, "Waiting for " + livingEntity.getName().getString() + " to land before throwing");
                }
                primaryActive = true;
                return false;
            }
        } else if (str == null) {
            return false;
        } else {
            if (!active) {
                NebulaChatLogger.logText(str, "Waiting to see how " + livingEntity.getName().getString() + " moves before throwing");
            }
            active = true;
            return false;
        }
    }

    public static final Double dispatchHandlerCallback(Function1 callback, Object obj) {
        return (Double) callback.invoke(obj);
    }

    private double resolveBounds(AABB bounds, Vec3 vec2) {
        final kotlin.jvm.functions.Function1 captured1 = vec -> ShurikenThrowTask.computePosition(vec2, (Vec3) vec);
        return KotlinReflectBridge.unboxDouble(bounds.clip(vec2, bounds.getCenter()).map(((java.util.function.Function) arg -> ShurikenThrowTask.dispatchHandlerCallback(captured1, arg))).orElse(0.0));
    }

    public final Integer getShurikenThrow() {
        String[] strs = new String[] { "FAKE_SHURIKEN" };
        return SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
    }

    public final boolean canLivingEntity(LivingEntity livingEntity) {
        return this.canLivingEntity(livingEntity, null, null);
    }

    public static final Double computePosition(Vec3 vec, Vec3 vec2) {
        return vec2.distanceTo(vec);
    }

    public final boolean canLivingEntityNow(LivingEntity livingEntity, AimSettings aimSettings, String str) {
        return this.canLivingEntity(livingEntity, aimSettings, str);
    }

    private double resolveComponent(BowWeaponHandler.TargetMotionTracker targetMotionTracker, Vec3 vec) {
        double value = ServerPingTracker.INSTANCE.getDistancePrimary() / 50.0 + (double) Math.min(targetMotionTracker.getTicksSinceMove(), targetMotionTracker.getUpdateIntervalTicks());
        return value + Math.max(0.0, this.resolveBounds(targetMotionTracker.getBoundingBoxAt(targetMotionTracker.predictPosition(value)), vec) - 1.5) / 1.0;
    }

    public final void updateShurikenThrow() {
        component = null;
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
        entity = null;
        active = false;
        currentActive = false;
        primaryActive = false;
    }

    private boolean canPosition(Vec3 vec, Rotation rotation, double doubleVal, LivingEntity livingEntity, String str) {
        boolean flag = false;
        if (RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, vec, rotation, doubleVal, false, false, false, false, null, 248, null).getType() != HitResult.Type.MISS) {
            return true;
        } else {
            Vec3 vec2 = vec.add(rotation.getPosition().scale(doubleVal));
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(new AABB(vec, vec2).inflate(0.6));
            Iterator it = sequence.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                Object item;
                label72: {
                    item = it.next();
                    Entity entity2 = (Entity) item;
                    if (entity2 instanceof LivingEntity && !(entity2 instanceof ArmorStand) && entity2 != livingEntity && entity2 != MinecraftAccessor.getPlayer() && !MobHeadTextureUtil.matchesEntityPrimaryAlt((LivingEntity) entity2) && !((LivingEntity) entity2).getBoundingBox().intersects(livingEntity.getBoundingBox())) {
                        AABB bounds = ((LivingEntity) entity2).getBoundingBox().inflate(0.6);
                        if (bounds.contains(vec) || bounds.clip(vec, vec2).isPresent()) {
                            flag = true;
                            break label72;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    obj = item;
                    break;
                }
            }
            obj = (Entity) obj;
            if ((Entity) obj == null) {
                return false;
            } else {
                Entity entity3 = (Entity) obj;
                if (str == null) {
                    return true;
                } else {
                    if (entity3 != entity) {
                        NebulaChatLogger.logText(str, entity3.getName().getString() + " is in the way of the shuriken, aiming again");
                    }
                    entity = entity3;
                    return true;
                }
            }
        }
    }
}
