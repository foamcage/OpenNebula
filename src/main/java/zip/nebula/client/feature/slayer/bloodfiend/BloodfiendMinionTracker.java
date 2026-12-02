package zip.nebula.client.feature.slayer.bloodfiend;

import com.github.benmanes.caffeine.cache.Cache;
import java.util.HashMap;
import java.util.Map;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.rift.vampire.VampireSlayerAutoImpelFeature;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.entity.SkullTextureResolver;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;

public final class BloodfiendMinionTracker {
    private final Map<LivingEntity, CooldownTimer> unreachableClotgoyles = new HashMap<>();
    private LivingEntity retaliationTarget;
    private int retaliationHitsRemaining;
    private VecPathTarget voidRetreatTarget;
    private final PathfindingEngine.Settings voidRetreatSettings;

    public BloodfiendMinionTracker(String macroName) {
        WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.NEVER, false, true);
        this.voidRetreatSettings = new PathfindingEngine.Settings(
            reason -> onVoidRetreatPathFailed(macroName),
            0.2,
            walkSettings
        );
    }

    private Unit onVoidRetreatPathFailed(String macroName) {
        this.voidRetreatTarget = SpatialTargetFactory.fromVec3(MinecraftAccessor.getPlayer().position());
        NebulaChatLogger.processTextSecondary(macroName, "No safe path away from the void. Waiting for the boss.");
        return Unit.INSTANCE;
    }

    public void clearClotgoyleCooldowns() {
        this.unreachableClotgoyles.clear();
    }

    public void resetBossState() {
        if (this.voidRetreatTarget != null) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        this.voidRetreatTarget = null;
        this.retaliationTarget = null;
    }

    public void stopVoidRetreatPathIfPresent() {
        if (this.voidRetreatTarget != null) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
    }

    public void clearRetaliationTarget() {
        this.retaliationTarget = null;
    }

    public void markCurrentTargetUnreachableIfClotgoyle(String macroName) {
        CombatTarget currentTarget = FireVeilController.INSTANCE.getFB();
        LivingEntity entity = currentTarget != null ? currentTarget.getTargetEntity() : null;
        if (entity == null) {
            return;
        }
        if (CollectionsKt.contains(VampireSlayerAutoImpelFeature.INSTANCE.getSnapshot().getClotgoyles(), entity)
            && !this.unreachableClotgoyles.containsKey(entity)) {
            this.unreachableClotgoyles.put(entity, new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS)));
            NebulaChatLogger.logText(macroName, "Can't reach Clotgoyle, ignoring it until it can be hit again");
        }
    }

    @SuppressWarnings("unchecked")
    public LivingEntity findReachableClotgoyle(
        VampireSlayerAutoImpelFeature.Snapshot snapshot,
        Cache entityScoreCache,
        MeleeCombatStrategy meleeStrategy,
        String macroName
    ) {
        this.unreachableClotgoyles.keySet().retainAll(snapshot.getClotgoyles());
        LivingEntity closest = null;
        double closestDistSq = Double.POSITIVE_INFINITY;
        boolean recheckedThisTick = false;

        for (RemotePlayer clotgoyle : (Iterable<RemotePlayer>) snapshot.getClotgoyles()) {
            if (entityScoreCache.getIfPresent(clotgoyle) != null) {
                continue;
            }
            CooldownTimer cooldown = this.unreachableClotgoyles.get(clotgoyle);
            if (cooldown != null) {
                if (recheckedThisTick || !CooldownTimer.hasElapsedWithDefaults(cooldown, false, 1, null)) {
                    continue;
                }
                recheckedThisTick = true;
                if (!canWalkToMeleeTarget(clotgoyle, meleeStrategy)) {
                    cooldown.reset();
                    continue;
                }
                this.unreachableClotgoyles.remove(clotgoyle);
                NebulaChatLogger.logText(macroName, "Clotgoyle is reachable again");
            }

            double distSq = MinecraftAccessor.getPlayer().distanceToSqr(clotgoyle);
            if (distSq < closestDistSq) {
                closestDistSq = distSq;
                closest = clotgoyle;
            }
        }
        return closest;
    }

    private boolean canWalkToMeleeTarget(LivingEntity target, MeleeCombatStrategy meleeStrategy) {
        int weaponSlot = SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1;
        double weaponRange = SkyBlockItemUtils.resolveEntries(MinecraftAccessor.getPlayer().getInventory().getItem(weaponSlot));
        Vec3 attackSpot = meleeStrategy.resolvePosition(target, 2.0, weaponRange, CombatTargetExtensions.asCombatTarget(target));
        return attackSpot != null
            && BloodfiendArenaPositioner.hasShortWalkRoute(PathGeometryHelper.INSTANCE.getSnappedStartPos(), attackSpot);
    }

    @SuppressWarnings("unchecked")
    public LivingEntity resolveRetaliationTarget(Cache entityScoreCache) {
        LivingEntity target = this.retaliationTarget;
        if (target == null) {
            return null;
        }
        if (target.isAlive()
            && MobHeadTextureUtil.matchesEntityAlt(target)
            && entityScoreCache.getIfPresent(target) == null
            && MinecraftAccessor.getPlayer().distanceToSqr(target) <= 64.0) {
            return target;
        }
        this.retaliationTarget = null;
        return null;
    }

    public void recordHitOnEntity(LivingEntity hitEntity, boolean inFightBossPhase, String macroName) {
        if (hitEntity == this.retaliationTarget && inFightBossPhase) {
            this.retaliationHitsRemaining--;
            if (this.retaliationHitsRemaining <= 0) {
                NebulaChatLogger.logText(macroName, "Hit the attacker back, returning to the boss");
                this.retaliationTarget = null;
            }
        }
    }

    public void triggerVoidRetreatIfBossNearVoid(
        LivingEntity failedTarget,
        boolean bossInSpecialMechanic,
        BloodfiendIchorTracker ichorTracker,
        BloodfiendArenaPositioner positioner,
        Runnable stopCombatTask
    ) {
        VampireSlayerAutoImpelFeature.Snapshot snapshot = VampireSlayerAutoImpelFeature.INSTANCE.getSnapshot();
        if (failedTarget != snapshot.getBoss()
            || bossInSpecialMechanic
            || !JumpTrajectorySimulator.INSTANCE.isTargetEntity(failedTarget)) {
            return;
        }

        ichorTracker.updateEnabled();
        stopCombatTask.run();
        positioner.stopMechanicWalk();
        VampireSlayerAutoImpelFeature.INSTANCE.updateAutoImpelLocal();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();

        Vec3 safeSpot = positioner.findSafeStandableVec(failedTarget.position(), 4.0, null);
        if (safeSpot == null) {
            safeSpot = MinecraftAccessor.getPlayer().position();
        }
        this.voidRetreatTarget = SpatialTargetFactory.fromVec3(safeSpot);
    }

    public boolean tickVoidRetreat(
        VampireSlayerAutoImpelFeature.Snapshot snapshot,
        boolean bossInSpecialMechanic,
        Runnable stopCombatTask,
        Runnable releaseAimTask
    ) {
        VecPathTarget retreatTarget = this.voidRetreatTarget;
        if (retreatTarget == null) {
            return false;
        }

        LivingEntity boss = snapshot.getBoss();
        boolean shouldKeepRetreating = boss == null
            || (!bossInSpecialMechanic && JumpTrajectorySimulator.INSTANCE.isEntity(boss));
        if (!shouldKeepRetreating) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.voidRetreatTarget = null;
            return false;
        }

        stopCombatTask.run();
        releaseAimTask.run();
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
        if (MinecraftAccessor.getPlayer().position().distanceToSqr(retreatTarget.getTargetPosition()) <= 0.04) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            InputController.INSTANCE.releaseMovementKeys();
            LivingEntity trackedBoss = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
            if (trackedBoss != null && !MobHeadTextureUtil.matchesEntityAlt(trackedBoss)) {
                SlayerBossEntityTracker.INSTANCE.updateLivingEntity();
            }
        } else {
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE,
                retreatTarget,
                null,
                this.voidRetreatSettings,
                null,
                10,
                null
            );
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    public void handleHurtPacket(ClientboundHurtAnimationPacket packet, Cache entityScoreCache) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        if (player == null || level == null || packet.id() != player.getId() || !player.isAlive()) {
            return;
        }

        VampireSlayerAutoImpelFeature.Snapshot snapshot = VampireSlayerAutoImpelFeature.INSTANCE.getSnapshot();
        CombatTarget activeTarget = FireVeilController.INSTANCE.isRunning() ? FireVeilController.INSTANCE.getFB() : null;
        LivingEntity attacker = findLikelyAttacker(player, level, snapshot, activeTarget);
        if (attacker == null) {
            return;
        }

        entityScoreCache.invalidate(attacker);
        if (attacker != this.retaliationTarget) {
            this.retaliationHitsRemaining = RangesKt.random(new IntRange(1, 2), Random.Default);
        }
        this.retaliationTarget = attacker;
    }

    private LivingEntity findLikelyAttacker(
        LocalPlayer player,
        ClientLevel level,
        VampireSlayerAutoImpelFeature.Snapshot snapshot,
        CombatTarget activeCombatTarget
    ) {
        LivingEntity best = null;
        double bestDistSq = 16.0;
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(4.0))) {
            if (!isEligibleAttacker(candidate, snapshot, activeCombatTarget)) {
                continue;
            }
            double distSq = player.distanceToSqr(candidate);
            if (distSq <= bestDistSq && isFacingAndVisibleToPlayer(player, candidate)) {
                bestDistSq = distSq;
                best = candidate;
            }
        }
        return best;
    }

    private boolean isEligibleAttacker(
        LivingEntity candidate,
        VampireSlayerAutoImpelFeature.Snapshot snapshot,
        CombatTarget activeCombatTarget
    ) {
        if (!candidate.isAlive()
            || candidate.isInvisible()
            || (activeCombatTarget != null && activeCombatTarget.matchesEntity(candidate))
            || this.unreachableClotgoyles.containsKey(candidate)) {
            return false;
        }
        return candidate == snapshot.getBoss()
            || CollectionsKt.contains(snapshot.getClotgoyles(), candidate)
            || (SkullTextureResolver.INSTANCE.canHandleEntityPrimary(candidate)
                && !SkullTextureResolver.INSTANCE.canHandleEntityFallback(candidate));
    }

    private boolean isFacingAndVisibleToPlayer(LocalPlayer player, LivingEntity candidate) {
        Rotation toPlayer = Rotation.COMPANION.resolveRotationSecondary(player.getEyePosition(), candidate.getEyePosition());
        if (Math.abs(Rotation.COMPANION.resolveFactorAlt(candidate.yHeadRot - toPlayer.getYaw())) >= 45.0F) {
            return false;
        }
        return RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE,
            player.getEyePosition(),
            candidate.getEyePosition(),
            false,
            false,
            false,
            false,
            null,
            124,
            null
        ).getType() == Type.MISS;
    }
}
