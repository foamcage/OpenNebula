package zip.nebula.client.feature.combat.core;

import java.util.Iterator;
import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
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

public final class ShurikenThrowTask {

    public static final ShurikenThrowTask INSTANCE = new ShurikenThrowTask();

    public static BowWeaponHandler.TargetMotionTracker component;
    public static RotationHandle rotationHandle;
    public static Entity entity;
    public static boolean active;
    public static boolean currentActive;
    public static boolean primaryActive;

    public static final Double dispatchHandlerCallback(Function1 callback, Object obj) {
        return (Double) callback.invoke(obj);
    }

    public static final Double computePosition(Vec3 vec, Vec3 vec2) {
        return vec2.distanceTo(vec);
    }

    public final Integer getShurikenThrow() {
        String[] itemIds = new String[] { "FAKE_SHURIKEN" };
        return SkyBlockMenuHelper.INSTANCE.resolveCount(itemIds);
    }

    public final boolean canLivingEntity(LivingEntity livingEntity) {
        return this.canLivingEntity(livingEntity, null, null);
    }

    public final boolean canLivingEntityNow(LivingEntity livingEntity, AimSettings aimSettings, String logPrefix) {
        return this.canLivingEntity(livingEntity, aimSettings, logPrefix);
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

    private boolean canLivingEntity(LivingEntity livingEntity, AimSettings aimSettings, String logPrefix) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        BowWeaponHandler.TargetMotionTracker tracker = getOrCreateTracker(livingEntity);
        tracker.update(player.tickCount);

        if (livingEntity.getY() - MobHeadTextureUtil.transformVec(livingEntity.position()).y <= 0.1) {
            currentActive = true;
        }

        Vec3 throwOrigin = MobHeadTextureUtil.resolveVecForPlayer(player)
            .add(0.0, MobHeadTextureUtil.resolveDistanceForPlayerPrimary(player), 0.0);
        boolean closeRange = this.resolveBounds(tracker.getBoundingBoxAt(tracker.getInterpolatedPos()), throwOrigin) <= 1.5;
        double estimatedLeadTicks = this.resolveComponent(tracker, throwOrigin);
        boolean stableEnough = closeRange || (tracker.getEstimatedVelocity().length() + tracker.getVelocityJitter()) * estimatedLeadTicks <= 0.3;
        boolean hasJitter = tracker.getVelocityJitter() > 0.0;
        double appliedLeadTicks = !stableEnough && !hasJitter ? estimatedLeadTicks : 0.0;

        AABB predictedBox = tracker.getBoundingBoxAt(tracker.predictPosition(appliedLeadTicks));
        if (aimSettings != null) {
            rotationHandle = RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new PositionAim(predictedBox.getCenter()),
                aimSettings,
                false,
                4,
                null
            );
        }

        if (!stableEnough && hasJitter) {
            return logWaitForMovement(livingEntity, logPrefix);
        }
        active = false;

        if (!closeRange && !currentActive && !tracker.isFlyingOrNoGravity()) {
            return logWaitForLanding(livingEntity, logPrefix);
        }
        primaryActive = false;

        return attemptThrow(player, livingEntity, throwOrigin, predictedBox, appliedLeadTicks, logPrefix);
    }

    private BowWeaponHandler.TargetMotionTracker getOrCreateTracker(LivingEntity livingEntity) {
        if (component != null && component.getEntity() == livingEntity) {
            return component;
        }
        BowWeaponHandler.TargetMotionTracker created = new BowWeaponHandler.TargetMotionTracker(livingEntity);
        component = created;
        currentActive = false;
        return created;
    }

    private boolean logWaitForMovement(LivingEntity livingEntity, String logPrefix) {
        if (logPrefix == null) {
            return false;
        }
        if (!active) {
            NebulaChatLogger.logText(logPrefix, "Waiting to see how " + livingEntity.getName().getString() + " moves before throwing");
        }
        active = true;
        return false;
    }

    private boolean logWaitForLanding(LivingEntity livingEntity, String logPrefix) {
        if (logPrefix == null) {
            return false;
        }
        if (!primaryActive) {
            NebulaChatLogger.logText(logPrefix, "Waiting for " + livingEntity.getName().getString() + " to land before throwing");
        }
        primaryActive = true;
        return false;
    }

    private boolean attemptThrow(
        LocalPlayer player,
        LivingEntity livingEntity,
        Vec3 throwOrigin,
        AABB predictedBox,
        double appliedLeadTicks,
        String logPrefix
    ) {
        if (!isHoldingReadyShuriken(player, logPrefix)) {
            return false;
        }
        HitResult blockCheck = RaycastUtil.raycastCombinedByRotationDefault(
            RaycastUtil.INSTANCE,
            player.getEyePosition(),
            Rotation.COMPANION.getRotationSecondary(),
            0.0,
            0.0,
            null,
            false,
            false,
            null,
            252,
            null
        );
        if (blockCheck.getType() == HitResult.Type.BLOCK) {
            return false;
        }

        Rotation viewRotation = Rotation.COMPANION.resolveRotation(player);
        Double clipDistance = computeClipDistance(predictedBox, throwOrigin, viewRotation);
        if (clipDistance == null) {
            return false;
        }
        if (clipDistance > 0.0 && this.canPosition(throwOrigin, viewRotation, clipDistance, livingEntity, logPrefix)) {
            return false;
        }
        if (logPrefix == null) {
            return true;
        }

        InputController.INSTANCE.rightClick();
        double formattedDistance = NebulaRuntime.computeDistance(clipDistance, 1);
        double formattedLead = NebulaRuntime.computeDistance(appliedLeadTicks, 1);
        NebulaChatLogger.logText(
            logPrefix,
            "Threw a shuriken at " + formattedDistance + " blocks, leading by " + formattedLead + " ticks"
        );
        this.updateShurikenThrow();
        return true;
    }

    private boolean isHoldingReadyShuriken(LocalPlayer player, String logPrefix) {
        if (logPrefix == null) {
            return true;
        }
        boolean holdingShuriken = Objects.equals(SkyBlockItemUtils.resolveText(player.getMainHandItem()), "FAKE_SHURIKEN");
        return holdingShuriken && !HotbarSwapManager.INSTANCE.isState() && !player.isUsingItem();
    }

    private Double computeClipDistance(AABB predictedBox, Vec3 throwOrigin, Rotation viewRotation) {
        if (predictedBox.contains(throwOrigin)) {
            return 0.0;
        }
        Vec3 rayEnd = throwOrigin.add(viewRotation.getPosition().scale(25.0));
        Vec3 hitVec = predictedBox.clip(throwOrigin, rayEnd).orElse(null);
        return hitVec != null ? hitVec.distanceTo(throwOrigin) : null;
    }

    private double resolveBounds(AABB bounds, Vec3 origin) {
        return bounds.clip(origin, bounds.getCenter())
            .map(hitVec -> computePosition(origin, hitVec))
            .orElse(0.0);
    }

    private double resolveComponent(BowWeaponHandler.TargetMotionTracker tracker, Vec3 origin) {
        double baseLead = ServerPingTracker.INSTANCE.getDistancePrimary() / 50.0
            + (double) Math.min(tracker.getTicksSinceMove(), tracker.getUpdateIntervalTicks());
        AABB predictedBox = tracker.getBoundingBoxAt(tracker.predictPosition(baseLead));
        return baseLead + Math.max(0.0, this.resolveBounds(predictedBox, origin) - 1.5);
    }

    private boolean canPosition(Vec3 origin, Rotation rotation, double distance, LivingEntity target, String logPrefix) {
        HitResult blockRay = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            origin,
            rotation,
            distance,
            false,
            false,
            false,
            false,
            null,
            248,
            null
        );
        if (blockRay.getType() != HitResult.Type.MISS) {
            return true;
        }

        Vec3 endVec = origin.add(rotation.getPosition().scale(distance));
        Entity blocker = findBlockingEntity(origin, endVec, target);
        if (blocker == null) {
            return false;
        }
        if (logPrefix != null) {
            if (blocker != entity) {
                NebulaChatLogger.logText(logPrefix, blocker.getName().getString() + " is in the way of the shuriken, aiming again");
            }
            entity = blocker;
        }
        return true;
    }

    private Entity findBlockingEntity(Vec3 origin, Vec3 endVec, LivingEntity target) {
        Sequence candidates = MobHeadTextureUtil.resolveSequenceForBounds(new AABB(origin, endVec).inflate(0.6));
        Iterator iterator = candidates.iterator();
        while (iterator.hasNext()) {
            Entity candidate = (Entity) iterator.next();
            if (isBlockingCandidate(candidate, target, origin, endVec)) {
                return candidate;
            }
        }
        return null;
    }

    private boolean isBlockingCandidate(Entity candidate, LivingEntity target, Vec3 origin, Vec3 endVec) {
        if (!(candidate instanceof LivingEntity livingCandidate) || candidate instanceof ArmorStand) {
            return false;
        }
        if (candidate == target || candidate == MinecraftAccessor.getPlayer()) {
            return false;
        }
        if (MobHeadTextureUtil.matchesEntityPrimaryAlt(livingCandidate)) {
            return false;
        }
        if (livingCandidate.getBoundingBox().intersects(target.getBoundingBox())) {
            return false;
        }
        AABB inflatedBox = livingCandidate.getBoundingBox().inflate(0.6);
        return inflatedBox.contains(origin) || inflatedBox.clip(origin, endVec).isPresent();
    }
}
