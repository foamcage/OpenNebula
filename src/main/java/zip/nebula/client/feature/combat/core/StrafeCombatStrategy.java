package zip.nebula.client.feature.combat.core;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;

public class StrafeCombatStrategy extends CombatStrategy {

    public final StrafeCombatStrategy.FlayWeaponSettings nestedState;
    public final double distance;
    public final double primaryDistance;
    public final double secondaryDistance;
    public final double alternateDistance;
    public final InputController.CpsClicker primaryNestedState;
    public EntityFollowGoal clientClass;
    public List items;
    public int count;
    public boolean enabled;

    public StrafeCombatStrategy() {
        this(null, 1, null);
    }

    public StrafeCombatStrategy(StrafeCombatStrategy.FlayWeaponSettings flayWeaponSettings, int idx, DefaultConstructorMarker defaultMarker) {
        this((idx & 1) != 0 ? new StrafeCombatStrategy.FlayWeaponSettings(0.0, null, 3, null) : flayWeaponSettings);
    }

    public StrafeCombatStrategy(StrafeCombatStrategy.FlayWeaponSettings nestedState2) {
        super();
        this.nestedState = nestedState2;
        this.distance = 13.0;
        this.primaryDistance = this.nestedState.getMinDistance();
        this.secondaryDistance = (this.distance + this.primaryDistance) / 2.0;
        this.alternateDistance = 0.1;
        this.primaryNestedState = new InputController.CpsClicker(6, 7);
        this.items = CollectionsKt.emptyList();
        this.enabled = true;
    }

    public static final Vec3 createPosition(LivingEntity livingEntity, double radius, int idx) {
        double angle = (Math.PI * 2.0) * (double) idx / 24.0;
        return new Vec3(
            livingEntity.position().x + radius * Math.cos(angle),
            livingEntity.position().y,
            livingEntity.position().z + radius * Math.sin(angle)
        );
    }

    public static final Double resolveValue(double step, double current) {
        return current + step;
    }

    public static final boolean isStrafeCombatStrategy(StrafeCombatStrategy strafeCombatStrategy, Vec3 vec) {
        return !strafeCombatStrategy.isPositionBlacklisted(vec);
    }

    public static final Vec3 resolvePositionAlt(StrafeCombatStrategy strafeCombatStrategy, Vec3 vec) {
        return strafeCombatStrategy.resolveStandPosition(vec);
    }

    public static boolean hasStrafeCombatStrategy(
        StrafeCombatStrategy strafeCombatStrategy,
        LivingEntity livingEntity,
        Rotation rotation,
        boolean ignoreRange,
        int mask,
        Object defaultMarker
    ) {
        if (defaultMarker != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: canShoot");
        }
        Rotation resolvedRotation = (mask & 2) != 0 ? Rotation.COMPANION.getRotationAlt() : rotation;
        boolean resolvedIgnoreRange = (mask & 4) != 0 ? false : ignoreRange;
        return strafeCombatStrategy.isTargetEntity(livingEntity, resolvedRotation, resolvedIgnoreRange);
    }

    public static final boolean isArmorStand(ArmorStand armorStand) {
        return JumpTrajectorySimulator.INSTANCE.hasArmorStand(armorStand);
    }

    public static final boolean isStrafeCombatStrategyAlt(StrafeCombatStrategy strafeCombatStrategy, double ringDist) {
        return ringDist <= strafeCombatStrategy.distance + 0.01 && ringDist >= strafeCombatStrategy.primaryDistance - 0.01;
    }

    public static final boolean isDistance(double eyeHeight, LivingEntity livingEntity, StrafeCombatStrategy strafeCombatStrategy, Vec3 standPos) {
        if (strafeCombatStrategy.isInsideBlacklistedArea(standPos)) {
            return false;
        }
        Vec3 eyePos = standPos.add(0.0, eyeHeight, 0.0);
        Vec3 aimPoint = FlamingFlayController.INSTANCE.resolvePosition(livingEntity, eyePos);
        Rotation aimRotation = Rotation.COMPANION.resolveRotationSecondary(aimPoint, eyePos);
        Rotation reverseCheck = Rotation.COMPANION.resolveRotationSecondary(eyePos, aimPoint);
        return !JumpTrajectorySimulator.INSTANCE.isPosition(eyePos, reverseCheck)
            && FlamingFlayController.INSTANCE.canHandlePosition(
                eyePos,
                aimRotation,
                livingEntity.getBoundingBox(),
                FlamingFlayController.INSTANCE.getBiHandler(),
                livingEntity.getBoundingBox()
            )
            && !strafeCombatStrategy.isPosition(eyePos, aimRotation, livingEntity);
    }

    public static final Vec3 resolvePositionExtra(StrafeCombatStrategy strafeCombatStrategy, LivingEntity livingEntity) {
        return strafeCombatStrategy.computePreferredOrbitPoint(livingEntity);
    }

    public static final Sequence resolveSequence(LivingEntity livingEntity, double radius) {
        return SequencesKt.map(
            CollectionsKt.asSequence(RangesKt.until(0, 24)),
            number -> StrafeCombatStrategy.createPosition(livingEntity, radius, KotlinReflectBridge.unboxInt(number))
        );
    }

    public static final void processTarget(FireVeilController.CombatSettings combatSettings) {
        Runnable callback = combatSettings.getPathfindingSettings().getCallback();
        if (callback != null) {
            callback.run();
        }
    }

    public static final Unit resolveStrafeCombatStrategy(
        StrafeCombatStrategy strafeCombatStrategy,
        FireVeilController.CombatSettings combatSettings,
        String reason
    ) {
        if (strafeCombatStrategy.clientClass != null) {
            Vec3 targetPosition = strafeCombatStrategy.clientClass.getTargetPosition();
            if (targetPosition != null) {
                strafeCombatStrategy.blacklistPosition(targetPosition);
            }
        }
        strafeCombatStrategy.clientClass = null;

        Function1 handlerCallback = combatSettings.getPathfindingSettings().getHandlerCallback();
        if (handlerCallback != null) {
            handlerCallback.invoke(reason);
        }
        Runnable pathFailCallback = combatSettings.getPathFailCallback();
        if (pathFailCallback != null) {
            pathFailCallback.run();
        }
        return Unit.INSTANCE;
    }

    @Override
    public void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
        this.items = combatSettings.getBlacklistedAreas();
        LivingEntity target = combatTarget.getTargetEntity();
        refreshFollowGoal(target);

        Rotation eyeToTarget = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION,
            this.resolvePosition(target),
            null,
            2,
            null
        );
        if (JumpTrajectorySimulator.INSTANCE.isPosition(MinecraftAccessor.getPlayer().getEyePosition(), eyeToTarget)) {
            this.enabled = true;
        }

        if (hasStrafeCombatStrategy(this, target, null, false, 6, null)) {
            standAndAimAtTarget(target, combatSettings);
            return;
        }

        moveTowardOrbitSpot(target, combatSettings);
    }

    @Override
    public boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
        if (!this.isTargetEntity(combatTarget.getTargetEntity(), Rotation.COMPANION.getRotationAlt(), true)) {
            this.primaryNestedState.reset();
            return false;
        }
        if (JumpTrajectorySimulator.INSTANCE.isStatePrimary()) {
            this.primaryNestedState.reset();
            return false;
        }
        if (!this.primaryNestedState.tickRightClick()) {
            return false;
        }

        if (combatSettings.isOneTap()) {
            Runnable onKillCallback = combatSettings.getOnKillCallback();
            if (onKillCallback != null) {
                onKillCallback.run();
            }
            FireVeilController.INSTANCE.stopTask();
        }
        FireVeilController.INSTANCE.setCount(combatSettings);
        return true;
    }

    @Override
    public void resetStrategy() {
        this.clientClass = null;
        this.primaryNestedState.reset();
        this.items = CollectionsKt.emptyList();
        this.clearPositionBlacklist();
        this.count = 0;
        this.enabled = true;
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
    }

    public final Vec3 computePreferredOrbitPoint(LivingEntity livingEntity) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        double eyeHeight = MinecraftAccessor.getPlayer().getEyeHeight();
        List<ArmorStand> hazardStands = collectNearbyHazardStands(livingEntity);
        Sequence candidateSequence = buildOrbitCandidateSequence(livingEntity, eyeHeight);

        Iterator iterator = candidateSequence.iterator();
        if (!iterator.hasNext()) {
            return null;
        }

        Vec3 bestSpot = (Vec3) iterator.next();
        if (!iterator.hasNext()) {
            return bestSpot;
        }

        double bestScore = scoreOrbitCandidate(bestSpot, livingEntity, playerPos, hazardStands);
        while (iterator.hasNext()) {
            Vec3 candidate = (Vec3) iterator.next();
            double candidateScore = scoreOrbitCandidate(candidate, livingEntity, playerPos, hazardStands);
            if (Double.compare(bestScore, candidateScore) > 0) {
                bestSpot = candidate;
                bestScore = candidateScore;
            }
        }
        return bestSpot;
    }

    private void refreshFollowGoal(LivingEntity target) {
        if (this.clientClass != null && Objects.equals(this.clientClass.getEntity(), target)) {
            Vec3 preferredSpot = this.computePreferredOrbitPoint(target);
            boolean targetShifted = preferredSpot != null && !Objects.equals(preferredSpot, this.clientClass.getTargetPosition());
            if (!targetShifted) {
                return;
            }
        }
        this.clientClass = this.createEntityFollowGoal(
            target,
            entity -> StrafeCombatStrategy.resolvePositionExtra(this, (LivingEntity) entity)
        );
    }

    private void standAndAimAtTarget(LivingEntity target, FireVeilController.CombatSettings combatSettings) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        this.enabled = false;
        this.count = 0;
        MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
        this.processPosition(this.resolvePosition(target), combatSettings);
    }

    private void moveTowardOrbitSpot(LivingEntity target, FireVeilController.CombatSettings combatSettings) {
        boolean hasLineOfFire = canAimWhileMoving(target);
        if (hasLineOfFire) {
            this.processPosition(this.resolvePosition(target), combatSettings);
        }

        if (combatSettings.isNoWalking()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            if (!hasLineOfFire) {
                Runnable failCallback = combatSettings.getFailCallback();
                if (failCallback != null) {
                    failCallback.run();
                }
            }
            return;
        }

        if (this.enabled) {
            runPathfindingToOrbit(combatSettings, hasLineOfFire);
            return;
        }
        stepDirectlyTowardOrbit(target);
    }

    private boolean canAimWhileMoving(LivingEntity target) {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        Rotation aimRotation = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION,
            FlamingFlayController.INSTANCE.resolvePosition(target, eyePos),
            null,
            2,
            null
        );
        return FlamingFlayController.INSTANCE.canHandlePosition(
                eyePos,
                aimRotation,
                target.getBoundingBox(),
                FlamingFlayController.INSTANCE.getBiHandler(),
                target.getBoundingBox()
            )
            && !this.isPosition(eyePos, aimRotation, target);
    }

    private void runPathfindingToOrbit(FireVeilController.CombatSettings combatSettings, boolean hasLineOfFire) {
        SpatialTarget followTarget = this.clientClass;
        PathfindingEngine.Settings baseSettings = combatSettings.getPathfindingSettings();
        WalkSettings walkSettings = WalkSettings.copyWithDefaults(
            baseSettings.getWalk(),
            null,
            false,
            null,
            false,
            false,
            hasLineOfFire,
            null,
            null,
            false,
            0.0,
            null,
            2015,
            null
        );
        Runnable arrivalCallback = () -> StrafeCombatStrategy.processTarget(combatSettings);
        PathfindingEngine.Settings settings = PathfindingEngine.Settings.copyWithDefaults(
            baseSettings,
            arrivalCallback,
            reason -> StrafeCombatStrategy.resolveStrafeCombatStrategy(this, combatSettings, (String) reason),
            null,
            1.5,
            null,
            null,
            0.0,
            false,
            0L,
            walkSettings,
            null,
            null,
            null,
            null,
            null,
            null,
            false,
            130548,
            null
        );
        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, followTarget, null, settings, null, 10, null);
    }

    private void stepDirectlyTowardOrbit(LivingEntity target) {
        Vec3 goalPos = this.clientClass != null ? this.clientClass.getTargetPosition() : null;
        if (goalPos == null) {
            goalPos = target.position();
        }

        float moveYaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, goalPos, null, 2, null).getYaw();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        MovementController.moveAlongYawDefault(
            MovementController.INSTANCE,
            moveYaw,
            MinecraftAccessor.getPlayer().getYRot(),
            false,
            false,
            true,
            12,
            null
        );
        this.count = MinecraftAccessor.getPlayer().horizontalCollision ? this.count + 1 : 0;

        boolean pathSafe = JumpTrajectorySimulator.invokeWithDefaults(
            JumpTrajectorySimulator.INSTANCE,
            moveYaw,
            0.0,
            false,
            0,
            0.0,
            0,
            null,
            126,
            null
        );
        if (this.count > 5 || !pathSafe) {
            this.enabled = true;
            this.count = 0;
        }
    }

    private List<ArmorStand> collectNearbyHazardStands(LivingEntity livingEntity) {
        Vec3 center = livingEntity.position();
        double searchRadius = this.distance + 5.0;
        AABB searchBounds = new AABB(
            center.x - searchRadius - 1.0,
            center.y - searchRadius - 1.0,
            center.z - searchRadius - 1.0,
            center.x + searchRadius + 1.0,
            center.y + searchRadius + 1.0,
            center.z + searchRadius + 1.0
        );
        Sequence rawEntities = MobHeadTextureUtil.resolveSequenceForBounds(searchBounds);
        Sequence standsInRange = SequencesKt.filter(
            SequencesKt.filter(rawEntities, StrafeCombatStrategy.Holder.INSTANCE),
            new StrafeCombatStrategy.PositionEntry(center, searchRadius)
        );
        return SequencesKt.toList(
            SequencesKt.filter(standsInRange, stand -> StrafeCombatStrategy.isArmorStand((ArmorStand) stand))
        );
    }

    private Sequence buildOrbitCandidateSequence(LivingEntity livingEntity, double eyeHeight) {
        double ringStep = (this.distance - this.primaryDistance) / 3.0;
        List ringRadii = SequencesKt.toList(
            SequencesKt.takeWhile(
                SequencesKt.generateSequence(
                    Double.valueOf(this.primaryDistance),
                    number -> StrafeCombatStrategy.resolveValue(ringStep, KotlinReflectBridge.unboxDouble(number))
                ),
                number -> StrafeCombatStrategy.isStrafeCombatStrategyAlt(this, KotlinReflectBridge.unboxDouble(number))
            )
        );
        Sequence rawRings = SequencesKt.flatMap(
            CollectionsKt.asSequence(ringRadii),
            number -> StrafeCombatStrategy.resolveSequence(livingEntity, KotlinReflectBridge.unboxDouble(number))
        );
        Sequence standable = SequencesKt.mapNotNull(rawRings, vec -> StrafeCombatStrategy.resolvePositionAlt(this, (Vec3) vec));
        Sequence nonBlacklisted = SequencesKt.filter(standable, vec -> StrafeCombatStrategy.isStrafeCombatStrategy(this, (Vec3) vec));
        return SequencesKt.filter(nonBlacklisted, vec -> StrafeCombatStrategy.isDistance(eyeHeight, livingEntity, this, (Vec3) vec));
    }

    private double scoreOrbitCandidate(Vec3 candidate, LivingEntity target, Vec3 playerPos, List<ArmorStand> hazardStands) {
        double distToTarget = candidate.distanceTo(target.position());
        double bandDeviation = Math.abs(distToTarget - this.secondaryDistance);
        double distToPlayer = candidate.distanceTo(playerPos);
        double verticalPenalty = Math.abs(candidate.y - MinecraftAccessor.getPlayer().getY()) * 3.0;
        double hazardPenalty = computeHazardStandPenalty(candidate, hazardStands);
        return distToPlayer * 0.6 + bandDeviation * 1.5 + verticalPenalty + hazardPenalty + Random.Default.nextDouble(-0.2, 0.2);
    }

    private double computeHazardStandPenalty(Vec3 candidate, List<ArmorStand> hazardStands) {
        if (hazardStands.isEmpty()) {
            return 0.0;
        }
        double nearestDistance = 5.0;
        for (ArmorStand stand : hazardStands) {
            double clamped = RangesKt.coerceAtMost(candidate.distanceTo(stand.position()), 5.0);
            nearestDistance = Math.min(nearestDistance, clamped);
        }
        return (5.0 - nearestDistance) * 2.0;
    }

    private boolean isInsideBlacklistedArea(Vec3 point) {
        if (this.items instanceof Collection && ((Collection) this.items).isEmpty()) {
            return false;
        }
        for (Object item : this.items) {
            SpatialRegion region = (SpatialRegion) item;
            if (region.containsPoint(point)) {
                return true;
            }
        }
        return false;
    }

    private boolean isTargetEntity(LivingEntity livingEntity, Rotation rotation, boolean ignoreRange) {
        double dist = MinecraftAccessor.getPlayer().position().distanceTo(livingEntity.position());
        if (!ignoreRange && (dist > this.distance || dist < this.primaryDistance)) {
            return false;
        }

        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        if (!FlamingFlayController.INSTANCE.canHandlePosition(
            eyePos,
            rotation,
            livingEntity.getBoundingBox(),
            FlamingFlayController.INSTANCE.getBiHandler(),
            livingEntity.getBoundingBox()
        )) {
            return false;
        }

        Rotation targetRot = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION,
            this.resolvePosition(livingEntity),
            null,
            2,
            null
        );
        return !JumpTrajectorySimulator.INSTANCE.isPosition(eyePos, targetRot)
            && !this.isPosition(eyePos, rotation, livingEntity);
    }

    private Vec3 resolvePosition(LivingEntity livingEntity) {
        return FlamingFlayController.INSTANCE.resolvePosition(livingEntity, MinecraftAccessor.getPlayer().getEyePosition());
    }

    private void processPosition(Vec3 vec, FireVeilController.CombatSettings combatSettings) {
        FireVeilController.invokeWithDefaults(
            FireVeilController.INSTANCE,
            new PositionAim(vec, this.alternateDistance),
            FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null),
            false,
            4,
            null
        );
    }

    private boolean isPosition(Vec3 eyePos, Rotation rotation, LivingEntity target) {
        Function1 avoidFilter = this.nestedState.getEntityAvoidFilter();
        if (avoidFilter == null) {
            return false;
        }
        Iterable hitEntities = FlamingFlayController.INSTANCE.resolveItems(
            eyePos,
            rotation,
            FlamingFlayController.INSTANCE.getBiHandler()
        );
        if (hitEntities instanceof Collection && ((Collection) hitEntities).isEmpty()) {
            return false;
        }
        for (Object item : hitEntities) {
            LivingEntity candidate = (LivingEntity) item;
            if (!Objects.equals(candidate, target) && (Boolean) avoidFilter.invoke(candidate)) {
                return true;
            }
        }
        return false;
    }

    public record PositionEntry(Vec3 position, double distance) implements Function1 {

        public Boolean resolveActive(Entity entity) {
            return entity.position().distanceTo(this.position) < this.distance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive((Entity) obj);
        }
    }

    public static final class FlayWeaponSettings {

        public final double minDistance;
        public final Function1 entityAvoidFilter;

        public FlayWeaponSettings() {
            this(0.0, null, 3, null);
        }

        public FlayWeaponSettings(double minDistance2, Function1 entityAvoidFilter2) {
            this.minDistance = minDistance2;
            this.entityAvoidFilter = entityAvoidFilter2;
        }

        public FlayWeaponSettings(double minDistanceValue, Function1 avoidCallback, int mask, DefaultConstructorMarker defaultMarker) {
            this(resolveMinDistance(mask, minDistanceValue), resolveAvoidCallback(mask, avoidCallback));
        }

        private static double resolveMinDistance(int mask, double given) {
            return (mask & 1) != 0 ? 1.75 : given;
        }

        private static Function1 resolveAvoidCallback(int mask, Function1 given) {
            return (mask & 2) != 0 ? null : given;
        }

        public final double getMinDistance() {
            return this.minDistance;
        }

        public final Function1 getEntityAvoidFilter() {
            return this.entityAvoidFilter;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof StrafeCombatStrategy.FlayWeaponSettings that)) {
                return false;
            }
            return Double.compare(this.minDistance, that.minDistance) == 0
                && Objects.equals(this.entityAvoidFilter, that.entityAvoidFilter);
        }

        @Override
        public int hashCode() {
            int hash = Double.hashCode(this.minDistance);
            return hash * 31 + (this.entityAvoidFilter == null ? 0 : this.entityAvoidFilter.hashCode());
        }

        @Override
        public String toString() {
            return "FlayWeaponSettings(minDistance=" + this.minDistance + ", entityAvoidFilter=" + this.entityAvoidFilter + ")";
        }
    }

    public static final class Holder implements Function1 {

        public static final StrafeCombatStrategy.Holder INSTANCE = new StrafeCombatStrategy.Holder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }
}
