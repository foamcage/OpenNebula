package zip.nebula.client.feature.combat.weapons.melee;

import java.awt.Color;
import kotlin.Pair;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.MeleeBandEvaluator;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.MeleeMovementPlanner;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.feature.rift.crux.CruxTeleportValidator;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class MeleeStateHelper {

    private MeleeStateHelper() {
    }

    public static void renderDebugOverlay(MeleeCombatStrategy strategy, Render3DEvent render3DEvent) {
        if (!MeleeCombatStrategy.isExtendedEnabled()) {
            return;
        }
        strategy.oOnQ.processWorldRenderer(render3DEvent, strategy.fallbackNestedState);
        if (strategy.position != null) {
            WorldRender3D.INSTANCE.handleRenderDEvent(
                render3DEvent,
                WorldUtils.boxAround(strategy.position.add(0.0, 0.05, 0.0), 0.3, 0.05, 0.3),
                ColorUtil.withAlpha(Color.CYAN, 40),
                ColorUtil.withAlpha(Color.CYAN, 220),
                1.0,
                false,
                false
            );
        }
    }

    public static void resetEngagementState(MeleeCombatStrategy strategy) {
        strategy.clearPositionBlacklist();
        strategy.oOnQ.resetState();
        strategy.alternateClientClass.reset();
        strategy.primaryClientClass.processTarget();
        strategy.secondaryClientClass.reseed();
        strategy.meleeCombat.resetState();
        strategy.clientClass = null;
        strategy.secondaryNestedState = null;
        strategy.count = 0;
        strategy.alternateNestedState = null;
        strategy.primaryEnabled = false;
        strategy.primaryCount = 0;
        strategy.secondaryCount = strategy.secondaryClientClass.nextIntInRange(MeleeCombatStrategy.PRIMARY_INDEX_RANGE);
        strategy.fallbackNestedState = null;
        strategy.alternateCount = 0;
        strategy.fallbackCount = 0;
        strategy.position = null;
        strategy.extendedCount = 0;
        strategy.secondaryEnabled = false;
        strategy.alternateEnabled = false;
        strategy.extendedNestedState = null;
        strategy.fallbackClientClass = null;
        strategy.fallbackEnabled = false;
        strategy.filteredCount = 0;
        strategy.normalizedCount = 0;
        strategy.cachedCount = 0;
        strategy.resolvedCount = 0;
        strategy.checkedCount = strategy.secondaryClientClass.nextIntInRange(MeleeCombatStrategy.FALLBACK_INDEX_RANGE);
        strategy.internalCount = 0;
        strategy.directCount = RangesKt.random(MeleeCombatStrategy.INDEX_RANGE, Random.Default);
        releaseMovementOverrides(strategy);
    }

    public static void releaseMovementOverrides(MeleeCombatStrategy strategy) {
        if (strategy.enabled) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            strategy.enabled = false;
            strategy.stateValue = null;
        }
    }

    public static void applyJumpControls(
        MeleeCombatStrategy strategy,
        WalkPathExecutor.Controls controls,
        LivingEntity target,
        FireVeilController.CombatSettings combatSettings
    ) {
        double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), target.position());
        logModeIfChanged(strategy, MeleeCombatStrategy.Mode.JUMP, horizDist);
        controls.processTarget();
        strategy.enabled = true;
        strategy.stateValue = controls;
        strategy.fallbackEnabled = true;
        FireVeilController.invokeWithDefaults(
            FireVeilController.INSTANCE,
            new EntityAim(target, strategy.meleeCombat.getDistance(), 30.0, strategy.transformCallback),
            combatSettings.resolveRotationSettings(0.5),
            false,
            4,
            null
        );
    }

    public static void transitionMode(
        MeleeCombatStrategy strategy,
        MeleeCombatStrategy.Mode nextMode,
        String reason,
        double horizDist
    ) {
        if (nextMode == MeleeCombatStrategy.Mode.FOOTWORK) {
            strategy.alternateClientClass.reset();
            strategy.primaryEnabled = false;
        }
        strategy.secondaryNestedState = nextMode;
        strategy.count = 0;
        strategy.secondaryCount = strategy.secondaryClientClass.nextIntInRange(MeleeCombatStrategy.PRIMARY_INDEX_RANGE);
        Object previous = strategy.alternateNestedState != null ? strategy.alternateNestedState : "none";
        double formattedDist = NebulaRuntime.computeDistance(horizDist, 1);
        NebulaChatLogger.logText(
            "Melee Combat",
            "Phase " + previous + " -> " + nextMode + " (d=" + formattedDist + ", " + reason + ", " + strategy.text + ")"
        );
        strategy.alternateNestedState = nextMode;
    }

    public static void logModeIfChanged(MeleeCombatStrategy strategy, MeleeCombatStrategy.Mode mode, double horizDist) {
        if (mode != strategy.alternateNestedState) {
            Object previous = strategy.alternateNestedState != null ? strategy.alternateNestedState : "none";
            double formattedDist = NebulaRuntime.computeDistance(horizDist, 1);
            NebulaChatLogger.logText("Melee Combat", "Phase " + previous + " -> " + mode + " (d=" + formattedDist + ", " + strategy.text + ")");
            strategy.alternateNestedState = mode;
        }
    }

    public static void logMotionStateChange(MeleeCombatStrategy strategy, MobMotionTracker tracker) {
        if (tracker.getBehaviorState() != strategy.extendedNestedState) {
            strategy.extendedNestedState = tracker.getBehaviorState();
            double speed = NebulaRuntime.computeDistance(tracker.getHorizontalSpeed(), 2);
            double radial = NebulaRuntime.computeDistance(tracker.getRadialSpeed(), 2);
            NebulaChatLogger.logText(
                "Melee Combat",
                "Motion " + tracker.getBehaviorState() + " speed " + speed + ", radial " + radial + ", " + strategy.text
            );
        }
    }

    public static void handleArrival(
        boolean inExtendedReach,
        boolean elevatedTarget,
        MeleeBandEvaluator.PositionEntry entry,
        MeleeCombatStrategy strategy,
        Vec3 goalPos,
        FireVeilController.CombatSettings combatSettings,
        double horizDist
    ) {
        if (!inExtendedReach && !elevatedTarget && !entry.isEnabled()) {
            strategy.blacklistPosition(goalPos);
            strategy.oOnQ.registerPosition(goalPos);
            strategy.fallbackNestedState = null;
            strategy.position = null;
            return;
        }
        Runnable callback = combatSettings.getPathfindingSettings().getCallback();
        if (callback != null) {
            callback.run();
        }
        transitionMode(strategy, MeleeCombatStrategy.Mode.FOOTWORK, "arrived", horizDist);
    }

    public static void handlePathFailure(
        MeleeCombatStrategy strategy,
        Vec3 goalPos,
        CombatTarget combatTarget,
        double reach,
        double horizDist,
        FireVeilController.CombatSettings combatSettings,
        String reason
    ) {
        strategy.blacklistPosition(goalPos);
        strategy.oOnQ.registerPosition(goalPos);
        strategy.fallbackNestedState = null;
        strategy.position = null;
        if (canReachTarget(strategy, combatTarget, MinecraftAccessor.getPlayer().position(), reach)) {
            transitionMode(strategy, MeleeCombatStrategy.Mode.FOOTWORK, "walk failed, target in reach", horizDist);
            return;
        }
        if (combatSettings.getPathfindingSettings().getHandlerCallback() != null) {
            combatSettings.getPathfindingSettings().getHandlerCallback().invoke(reason);
        }
        Runnable pathFailCallback = combatSettings.getPathFailCallback();
        if (pathFailCallback != null) {
            pathFailCallback.run();
        }
    }

    public static WalkPathExecutor.Controls computeChargeControls(
        MeleeCombatStrategy strategy,
        LivingEntity target,
        MobMotionTracker tracker
    ) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 predicted = tracker.predictPosition(2.0);
        Pair pair = SlayerFootworkController.COMPANION.resolvePair(
            player.getYRot(),
            predicted.x - player.getX(),
            predicted.z - player.getZ(),
            new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null)
        );
        int forward = ((Number) pair.component1()).intValue();
        int strafe = ((Number) pair.component2()).intValue();
        WalkPathExecutor.Controls controls = new WalkPathExecutor.Controls(forward, strafe, forward > 0);
        return MeleeSpotEvaluator.isControlsPathSafe(strategy, controls, predicted, target.getY() < player.getY() - 1.0)
            ? controls
            : null;
    }

    public static boolean isSubmergedBelowTarget(LivingEntity target, boolean allowShallowLiquid) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return player.isInLiquid()
            && target.getY() > player.getY()
            && (allowShallowLiquid || player.isEyeInFluid(FluidTags.LAVA) || player.isEyeInFluid(FluidTags.WATER));
    }

    public static boolean isAirborneTypeOrRemotePlayer(LivingEntity target) {
        for (Class<?> airborneType : MeleeCombatStrategy.itemSet) {
            if (airborneType.isInstance(target)) {
                return true;
            }
        }
        return target instanceof RemotePlayer && !MobHeadTextureUtil.matchesPlayerPrimary((Player) target);
    }

    public static boolean isAttackableMob(Entity entity) {
        return entity instanceof LivingEntity living
            && living.isAlive()
            && !(entity instanceof ArmorStand)
            && !(entity instanceof Player)
            && !MobHeadTextureUtil.matchesEntity(living);
    }

    public static boolean isBlockingEntityInLine(
        MeleeCombatStrategy strategy,
        Entity entity,
        CombatTarget combatTarget,
        Vec3 eyePos,
        double reach,
        Rotation rotation
    ) {
        return isAttackableMob(entity)
            && CruxTeleportValidator.canCruxTeleportValidator(
                CruxTeleportValidator.INSTANCE, eyePos, combatTarget, reach, rotation, null, strategy.transformCallback, 8, null
            )
            && AimPointSampler.findBestVisiblePointDefault(
                combatTarget.getTargetEntity().getBoundingBox(), eyePos, reach, rotation.getPosition(), combatTarget.getTargetEntity(), null, 32, null
            ) == null;
    }

    public static boolean canReachTarget(MeleeCombatStrategy strategy, CombatTarget combatTarget, Vec3 standPos, double reach) {
        return MeleeCombatStrategy.valueWithDefaults(strategy, combatTarget, standPos, reach, 0.0, 4, null)
            || (MeleeCombatStrategy.invokeWithDefaults(strategy, combatTarget.getTargetEntity(), reach, null, 2, null)
                && strategy.canHitAtJumpPeak(combatTarget, standPos, reach));
    }

    public static boolean canHitFromEyeHeight(
        MeleeCombatStrategy strategy,
        CombatTarget combatTarget,
        Vec3 standPos,
        double reach,
        double eyeHeight
    ) {
        Vec3 eyePos = standPos.add(0.0, eyeHeight, 0.0);
        AABB box = combatTarget.getTargetEntity().getBoundingBox();
        Vec3 dir = box.getCenter().subtract(eyePos).normalize();
        return AimPointSampler.findBestVisiblePoint(box, eyePos, reach - 0.1, dir, combatTarget.getTargetEntity(), strategy.transformCallback) != null;
    }

    public static MeleeMovementPlanner.DistanceBand resolveDistanceBandForTarget(
        MeleeCombatStrategy strategy,
        LivingEntity target,
        double reach,
        boolean tanky,
        boolean fleeing,
        double eyeOffset
    ) {
        Vec3 groundBase = isAirborneTypeOrRemotePlayer(target) && !target.isInLiquid()
            ? MobHeadTextureUtil.transformVec(target.position())
            : MobHeadTextureUtil.resolveVecForEntity(target);
        boolean elevated = (isAirborneTypeOrRemotePlayer(target) || strategy.normalizedCount >= 15)
            && target.getY() - (groundBase.y + 1.62) > reach;
        double verticalAdjust = elevated
            ? MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer())
            : eyeOffset;
        return MeleeSpotEvaluator.computeDistanceBand(
            strategy,
            target,
            reach,
            tanky,
            fleeing,
            (Boolean) strategy.nestedState.getBackUp().invoke(),
            groundBase.y + verticalAdjust + 1.62
        );
    }
}
