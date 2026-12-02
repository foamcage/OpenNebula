package zip.nebula.client.feature.pelthunter;

import java.util.Objects;
import java.util.function.DoubleSupplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationSettings;

public final class PeltCombatController {
    private CombatStrategy combatStrategy = new MeleeCombatStrategy(null, 1, null);
    private EntityFollowGoal entityFollowGoal;
    private int combatPathFailures;
    private int targetPathFailures;
    private int knockbackCount;

    public CombatStrategy getCombatStrategy() {
        return this.combatStrategy;
    }

    public EntityFollowGoal getEntityFollowGoal() {
        return this.entityFollowGoal;
    }

    public void clearEntityFollowGoal() {
        this.entityFollowGoal = null;
    }

    public int getCombatPathFailures() {
        return this.combatPathFailures;
    }

    public int incrementCombatPathFailures() {
        return ++this.combatPathFailures;
    }

    public void resetCombatPathFailures() {
        this.combatPathFailures = 0;
    }

    public int incrementTargetPathFailures() {
        return ++this.targetPathFailures;
    }

    public void resetTargetPathFailures() {
        this.targetPathFailures = 0;
    }

    public int incrementKnockbackCount() {
        return ++this.knockbackCount;
    }

    public void resetCountersAndGoal() {
        this.entityFollowGoal = null;
        this.combatPathFailures = 0;
        this.targetPathFailures = 0;
        this.knockbackCount = 0;
    }

    public void configureWeaponStrategy(int weaponType, DoubleSupplier aimLeadDistanceSupplier) {
        this.combatStrategy = switch (weaponType) {
            case 1 -> new BowWeaponHandler(
                new BowWeaponHandler.BowWeaponSettings(
                    0.0,
                    0.0,
                    PeltCombatController::alwaysTrue,
                    false,
                    null,
                    null,
                    false,
                    false,
                    false,
                    false,
                    null,
                    false,
                    4091,
                    null
                )
            );
            case 2 -> new PeltCombatBehavior(
                new StraightLineWeaponHandler.StraightLineWeaponSettings(
                    70.0,
                    1.3,
                    false,
                    false,
                    null,
                    false,
                    0.25,
                    entity -> computeLeadOffset((LivingEntity) entity, aimLeadDistanceSupplier.getAsDouble()),
                    false,
                    316,
                    null
                )
            );
            case 3 -> new StrafeCombatStrategy(null, 1, null);
            default -> new MeleeCombatStrategy(null, 1, null);
        };
    }

    private static boolean alwaysTrue() {
        return true;
    }

    private static Vec3 computeLeadOffset(LivingEntity entity, double aimLeadDistance) {
        double distanceFactor = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(entity.getEyePosition()) / aimLeadDistance;
        return entity.position().subtract(entity.xo, entity.yo, entity.zo).scale(distanceFactor);
    }

    public boolean canAttackCurrentAnimal(PeltHunterFeature.MacroState currentState, int weaponSlotIndex) {
        Animal animal = PeltEspFeature.INSTANCE.getAnimal();
        if (animal == null || !animal.isAlive() || animal.isRemoved()) {
            return false;
        }

        Animal trackedEntity = this.entityFollowGoal != null ? (Animal) this.entityFollowGoal.getEntity() : null;
        if (!Objects.equals(trackedEntity, animal)) {
            this.entityFollowGoal = new EntityFollowGoal(animal);
        }
        this.entityFollowGoal.getTargetPosition();

        if (currentState == PeltHunterFeature.MacroState.ATTACKING && FireVeilController.INSTANCE.isRunning()) {
            CombatTarget currentTarget = FireVeilController.INSTANCE.getFB();
            if (Objects.equals(currentTarget != null ? currentTarget.getTargetEntity() : null, animal)) {
                return true;
            }
        }

        if (!MinecraftAccessor.getPlayer().onGround() && !MinecraftAccessor.getPlayer().isInWater()) {
            return false;
        }
        if (currentState == PeltHunterFeature.MacroState.TRAVEL_TO_TARGET
            && this.combatPathFailures > 0
            && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return false;
        }

        double maxRange = resolveEffectiveWeaponRange(this.combatStrategy, weaponSlotIndex);
        double distance = animal.distanceTo(MinecraftAccessor.getPlayer());
        if (distance >= maxRange) {
            return false;
        }

        boolean hasTrajectory = JumpTrajectorySimulator.invokeWithDefaults(
            JumpTrajectorySimulator.INSTANCE,
            animal,
            false,
            false,
            true,
            null,
            22,
            null
        );
        boolean withinCloseStraightRange = this.combatStrategy instanceof StraightLineWeaponHandler straightHandler
            && distance < straightHandler.getProjectileConfig().getMinRange();
        return hasTrajectory || withinCloseStraightRange;
    }

    private double resolveEffectiveWeaponRange(CombatStrategy strategy, int weaponSlotIndex) {
        if (strategy instanceof BowWeaponHandler bowHandler) {
            return bowHandler.getAimProfile().getWeaponRange();
        }
        if (strategy instanceof StraightLineWeaponHandler) {
            return 40.0;
        }
        if (strategy instanceof StrafeCombatStrategy) {
            return 13.0;
        }
        return SkyBlockItemUtils.resolveEntries(MinecraftAccessor.getPlayer().getInventory().getItem(weaponSlotIndex));
    }

    public void startEngagement(Animal animal, Runnable onKilled, Runnable onFailed, Runnable onPathFailed) {
        FireVeilController.INSTANCE.updateFB(
            CombatTargetExtensions.asCombatTarget(animal),
            new FireVeilController.CombatSettings(
                this.combatStrategy,
                new RotationSettings(0.0, true, false, null, null, null, null, 125, null),
                onKilled,
                onFailed,
                onPathFailed
            )
        );
    }

    public static final class PeltCombatBehavior extends StraightLineWeaponHandler {
        private final MeleeCombatStrategy meleeFallback = new MeleeCombatStrategy(null, 1, null);

        public PeltCombatBehavior(StraightLineWeaponSettings settings) {
            super(settings);
        }

        private boolean isWithinMeleeReach(CombatTarget combatTarget) {
            return MinecraftAccessor.getPlayer().position().distanceTo(combatTarget.getTargetEntity().position())
                < MinecraftAccessor.getPlayer().entityInteractionRange();
        }

        @Override
        public void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
            if (isWithinMeleeReach(combatTarget)) {
                this.meleeFallback.beginEngagement(combatTarget, combatSettings);
            } else {
                super.beginEngagement(combatTarget, combatSettings);
            }
        }

        @Override
        public boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
            if (isWithinMeleeReach(combatTarget)) {
                return this.meleeFallback.tickEngagement(combatTarget, combatSettings);
            }
            return super.tickEngagement(combatTarget, combatSettings);
        }

        @Override
        public void resetStrategy() {
            this.meleeFallback.resetStrategy();
            super.resetStrategy();
        }
    }
}
