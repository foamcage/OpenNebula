package zip.nebula.client.feature.slayer.tarantula;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.slayer.TarantulaSlayerContract;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class TarantulaCombatNavigator {
    private static final float[] STRAFE_YAW_OFFSETS = new float[]{0.0F, 45.0F, -45.0F, 90.0F, -90.0F};
    private static final Set<KClass<?>> COMBAT_TASK_CONTRACTS = SetsKt.setOf(
        new KClass<?>[]{
            Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.PressureBoss.class),
            Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.ClearNearbyMob.class),
            Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.KillBat.class),
            Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.FlamingFlayBoss.class),
            Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.ShootHatchlings.class)
        }
    );
    private static final Set<KClass<?>> STRAFE_MOVEMENT_CONTRACTS = SetsKt.setOf(
        new KClass<?>[]{
            Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.WaitForEggSpin.class),
            Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.ShootHatchlings.class)
        }
    );

    private final KeyMovementController keyMovement = new KeyMovementController();
    private final StrafeCombatStrategy flayStrategy = new StrafeCombatStrategy(
        new StrafeCombatStrategy.FlayWeaponSettings(2.0, entity -> TarantulaMobScanner.isFlayPlayerEntity((LivingEntity) entity))
    );
    private final BowWeaponHandler eggBowHandler;
    private final MeleeCombatStrategy bossMeleeStrategy = new MeleeCombatStrategy(
        new MeleeCombatStrategy.MeleeWeaponSettings(2.0, TarantulaCombatNavigator::alwaysFalse)
    );
    private final BowWeaponHandler bossBowHandler = new BowWeaponHandler(
        new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null)
    );
    private final BowWeaponHandler batBowHandler = new BowWeaponHandler(
        new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null)
    );
    private final MeleeCombatStrategy mobMeleeStrategy = new MeleeCombatStrategy(
        new MeleeCombatStrategy.MeleeWeaponSettings(2.0, TarantulaCombatNavigator::alwaysFalse)
    );
    private final CooldownTimer giantsSwordCooldown = new CooldownTimer(DurationKt.toDuration(30, DurationUnit.SECONDS));

    private WitherImpactController witherImpactController = new WitherImpactController(null, 0, 3, null);
    private KClass<?> activeContractClass;
    private Integer activeWeaponSlot;
    private ArmorStand currentTargetEgg;
    private boolean eggStrafingActive;
    private RotationHandle eggSpinAimHandle;
    private RotationHandle giantsSwordAimHandle;

    public TarantulaCombatNavigator(BooleanSupplier leftClickBowSupplier) {
        this.eggBowHandler = new BowWeaponHandler(
            new BowWeaponHandler.BowWeaponSettings(
                3.0,
                TarantulaCombatNavigator::alwaysTrue,
                leftClickBowSupplier::getAsBoolean,
                BowWeaponHandler.AimBodyPart.HEAD,
                false,
                true
            )
        );
    }

    private static boolean alwaysTrue() {
        return true;
    }

    private static boolean alwaysFalse() {
        return false;
    }

    public boolean isGiantsSwordOffCooldown() {
        return CooldownTimer.hasElapsedWithDefaults(this.giantsSwordCooldown, false, 1, null);
    }

    public void refreshWitherImpactController() {
        this.witherImpactController = new WitherImpactController(
            null,
            SlayerMainFeature.INSTANCE.getKillingBossOutOfManaWeaponSlot().intValue() - 1,
            1,
            null
        );
    }

    public void resetBossState() {
        this.activeContractClass = null;
        this.activeWeaponSlot = null;
        this.currentTargetEgg = null;
        this.releaseEggSpinAim();
        this.releaseGiantsSwordAim();
    }

    public void clearCurrentTargetEgg() {
        this.currentTargetEgg = null;
    }

    public void releaseEggSpinAim() {
        if (this.eggSpinAimHandle != null) {
            this.eggSpinAimHandle.processTarget();
            this.eggSpinAimHandle = null;
        }
    }

    public void releaseGiantsSwordAim() {
        if (this.giantsSwordAimHandle != null) {
            this.giantsSwordAimHandle.processTarget();
            this.giantsSwordAimHandle = null;
        }
    }

    public void updateContractTransitionAndWeaponSlot(TarantulaSlayerContract contract, Integer desiredSlot, String macroName) {
        KClass<?> nextClass = Reflection.getOrCreateKotlinClass(contract.getClass());
        if (!Objects.equals(nextClass, this.activeContractClass)) {
            NebulaChatLogger.logText(macroName, contract.toString());
            if (CollectionsKt.contains(COMBAT_TASK_CONTRACTS, this.activeContractClass)) {
                FireVeilController.INSTANCE.stopTask();
            }
            if (CollectionsKt.contains(STRAFE_MOVEMENT_CONTRACTS, this.activeContractClass)) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                this.keyMovement.releaseMovementKeys(true);
                InputController.INSTANCE.releaseMovementKeys();
                this.eggStrafingActive = false;
            }
            this.activeContractClass = nextClass;
            this.activeWeaponSlot = null;
        }

        if (!Objects.equals(desiredSlot, this.activeWeaponSlot) && !ActionLockRegistry.INSTANCE.isAnyLockActive()) {
            if (desiredSlot != null && !HotbarSlotStack.INSTANCE.isCount(desiredSlot, "slayer-killingbossweapon")) {
                HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, desiredSlot, "slayer-killingbossweapon", null, 4, null);
            }
            this.activeWeaponSlot = desiredSlot;
        }
    }

    public void executeContract(
        TarantulaSlayerContract contract,
        TarantulaEggScanner eggScanner,
        boolean inAttackRange,
        List<?> secondarySpawnPoints,
        int mobWeaponSlot,
        String macroName,
        Runnable onBossKilled,
        Runnable onBossFailed
    ) {
        if (!(contract instanceof TarantulaSlayerContract.WaitForEggSpin)) {
            this.releaseEggSpinAim();
        }
        if (!(contract instanceof TarantulaSlayerContract.GiantsSwordBats)) {
            this.releaseGiantsSwordAim();
        }

        switch (contract) {
            case TarantulaSlayerContract.PressureBoss pressure ->
                pressureBoss(pressure.getBoss(), inAttackRange, secondarySpawnPoints, onBossKilled, onBossFailed);
            case TarantulaSlayerContract.ShootHatchlings shoot ->
                shootHatchlings(shoot.getHatchlings(), eggScanner, TarantulaMobScanner.findBowSlot(), secondarySpawnPoints, macroName);
            case TarantulaSlayerContract.KillBat killBat ->
                engageBat(killBat.getBat());
            case TarantulaSlayerContract.ClearNearbyMob clearMob ->
                engageNearbyMob(clearMob.getMob(), mobWeaponSlot);
            case TarantulaSlayerContract.WaitForEggSpin waitSpin ->
                waitForEggSpin(waitSpin.getBoss(), secondarySpawnPoints);
            case TarantulaSlayerContract.FlamingFlayBoss flayBoss ->
                flamingFlayBoss(flayBoss.getBoss(), secondarySpawnPoints);
            case TarantulaSlayerContract.GiantsSwordBats gsBats ->
                useGiantsSwordOnBats(gsBats.getBoss(), TarantulaMobScanner.findGiantsSwordSlot(), macroName);
            case TarantulaSlayerContract.FinishHatchlingSpec _ -> {
                this.currentTargetEgg = null;
                eggScanner.completeHatchlingPhase(macroName);
            }
            case TarantulaSlayerContract.DoNothingSpec _ -> {
            }
            case null, default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void pressureBoss(
        LivingEntity boss,
        boolean inAttackRange,
        List<?> secondarySpawnPoints,
        Runnable onBossKilled,
        Runnable onBossFailed
    ) {
        CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(boss);
        CombatStrategy strategy = switch (SlayerMainFeature.INSTANCE.getKillingBossWeaponType()) {
            case 0 -> this.bossMeleeStrategy;
            case 1 -> this.bossBowHandler;
            case 2 -> this.witherImpactController;
            default -> throw new IllegalStateException("Invalid weapon type selected");
        };
        RotationSettings rotationSettings = new RotationSettings(
            SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(),
            true
        );
        PathfindingEngine.SneakPolicy sneakPolicy = inAttackRange
            ? PathfindingEngine.SneakPolicy.ALWAYS
            : PathfindingEngine.SneakPolicy.DYNAMIC;
        PathfindingEngine.Settings pathSettings = new PathfindingEngine.Settings(
            new WalkSettings(null, false, sneakPolicy, false, false, false, null, null, false, 0.0, null, 2043, null)
        );
        FireVeilController.INSTANCE.updateFB(
            combatTarget,
            new FireVeilController.CombatSettings(
                strategy,
                false,
                SlayerMainFeature.INSTANCE.getFireVeilUsage(),
                inAttackRange,
                rotationSettings,
                pathSettings,
                secondarySpawnPoints,
                onBossKilled,
                onBossFailed
            )
        );
    }

    private void flamingFlayBoss(LivingEntity boss, List<?> secondarySpawnPoints) {
        double scaledMultiplier = SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue() * 0.8;
        RotationSettings rotationSettings = new RotationSettings(scaledMultiplier, true);
        PathfindingEngine.Settings pathSettings = new PathfindingEngine.Settings(
            new WalkSettings(
                new PathRotationSettings(0.0, 0.0, 0.0, 0.0, scaledMultiplier, 0.0, false, 111, null),
                false,
                null,
                false,
                false,
                false,
                null,
                null,
                false,
                0.0,
                null,
                2046,
                null
            )
        );
        FireVeilController.INSTANCE.updateFB(
            CombatTargetExtensions.asCombatTarget(boss),
            new FireVeilController.CombatSettings(this.flayStrategy, rotationSettings, pathSettings, secondarySpawnPoints)
        );
    }

    private void engageBat(Bat bat) {
        FireVeilController.INSTANCE.updateFB(
            CombatTargetExtensions.asCombatTarget(bat),
            new FireVeilController.CombatSettings(this.batBowHandler, true, new RotationSettings(true))
        );
    }

    private void engageNearbyMob(LivingEntity mob, int mobWeaponSlot) {
        CombatStrategy strategy = MinecraftAccessor.getPlayer().getInventory().getItem(mobWeaponSlot).getItem() instanceof FishingRodItem
            ? this.flayStrategy
            : this.mobMeleeStrategy;
        FireVeilController.INSTANCE.updateFB(
            CombatTargetExtensions.asCombatTarget(mob),
            new FireVeilController.CombatSettings(
                strategy,
                true,
                SlayerMainFeature.INSTANCE.getFireVeilUsage(),
                SlayerMainFeature.INSTANCE.getFireVeilNearMobs(),
                true,
                new RotationSettings(true)
            )
        );
    }

    private void waitForEggSpin(LivingEntity boss, List<?> secondarySpawnPoints) {
        double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), boss.position());
        double verticalDiff = Math.abs(MinecraftAccessor.getPlayer().getY() - boss.getY());
        if (horizDist <= 12.0 && (verticalDiff < 1.5 || !boss.onGround())) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            strafeAtRingDistance(boss.position(), secondarySpawnPoints);
            Rotation aimAboveBoss = Rotation.Companion.invokeWithDefaultsSecondary(
                Rotation.COMPANION,
                boss.position().add(0.0, 9.7, 0.0),
                null,
                2,
                null
            );
            this.eggSpinAimHandle = RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new ViewAim(aimAboveBoss),
                new AimSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue()),
                false,
                4,
                null
            );
            return;
        }

        this.releaseEggSpinAim();
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromEntity(boss),
            null,
            new PathfindingEngine.Settings(secondarySpawnPoints),
            null,
            10,
            null
        );
    }

    private void useGiantsSwordOnBats(LivingEntity boss, Integer gsSlot, String macroName) {
        if (gsSlot == null || MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != gsSlot) {
            return;
        }
        List<Bat> nearbyBats = TarantulaMobScanner.findAliveBatsNearBoss(boss);
        if (nearbyBats.isEmpty()) {
            return;
        }

        Vec3 sum = Vec3.ZERO;
        for (Bat bat : nearbyBats) {
            sum = sum.add(bat.position());
        }
        Vec3 centroid = sum.scale(1.0 / (double) nearbyBats.size());
        float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, centroid, null, 2, null).getYaw();
        Rotation targetRotation = new Rotation(yaw, MinecraftAccessor.getPlayer().getXRot());
        RotationHandle handle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ViewAim(targetRotation, 5.0F),
            new AimSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue()),
            false,
            4,
            null
        );
        this.giantsSwordAimHandle = handle;

        if (handle.isStatePrimary() && HotbarSlotStack.INSTANCE.isState()) {
            this.releaseGiantsSwordAim();
            InputController.INSTANCE.rightClick();
            this.giantsSwordCooldown.reset();
            NebulaChatLogger.logText(macroName, "Used Giant's Sword ability on bats (" + nearbyBats.size() + " nearby)");
        }
    }

    private void shootHatchlings(
        List<?> rawHatchlings,
        TarantulaEggScanner eggScanner,
        Integer bowSlot,
        List<?> secondarySpawnPoints,
        String macroName
    ) {
        boolean anyLineOfSight = hasAnyVisibleHatchling(rawHatchlings);
        if (anyLineOfSight) {
            Vec3 centroid = computeEggCentroid(rawHatchlings);
            this.eggStrafingActive = strafeAtRingDistance(centroid, secondarySpawnPoints);
        } else if (this.eggStrafingActive) {
            this.keyMovement.releaseMovementKeys(true);
            this.eggStrafingActive = false;
        }

        ArmorStand selectedEgg = selectNextEggTarget(rawHatchlings, eggScanner);
        if (selectedEgg == null) {
            this.currentTargetEgg = null;
            FireVeilController.INSTANCE.stopIfRunning();
            return;
        }

        if (!Objects.equals(selectedEgg, this.currentTargetEgg)) {
            this.currentTargetEgg = selectedEgg;
            Integer hp = eggScanner.parseCurrentEggHp(selectedEgg);
            Object hpDisplay = hp != null ? hp : "?";
            int shotsLeft = eggScanner.computeShotsRemaining(selectedEgg);
            NebulaChatLogger.logText(
                macroName,
                "Egg at " + hpDisplay + " HP: " + shotsLeft + " shots of "
                    + eggScanner.getEstimatedDamagePerShot() + ", "
                    + eggScanner.getInFlightShotCount() + " on the way"
            );
        }

        eggScanner.refreshShotCooldownIfNeeded(bowSlot);
        FireVeilController.INSTANCE.updateFB(
            CombatTargetExtensions.asCombatTarget(selectedEgg),
            new FireVeilController.CombatSettings(
                this.eggBowHandler,
                false,
                false,
                false,
                false,
                anyLineOfSight,
                false,
                new RotationSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(), true),
                null,
                null,
                () -> eggScanner.recordShotOnEgg(selectedEgg),
                null,
                null,
                null,
                null,
                null,
                null,
                129886,
                null
            )
        );
    }

    private boolean hasAnyVisibleHatchling(List<?> hatchlings) {
        for (Object item : hatchlings) {
            if (TarantulaMobScanner.hasLineOfSight((LivingEntity) item)) {
                return true;
            }
        }
        return false;
    }

    private Vec3 computeEggCentroid(List<?> hatchlings) {
        Vec3 sum = Vec3.ZERO;
        for (Object item : hatchlings) {
            sum = sum.add(((ArmorStand) item).position());
        }
        return sum.scale(1.0 / (double) hatchlings.size());
    }

    private ArmorStand selectNextEggTarget(List<?> hatchlings, TarantulaEggScanner eggScanner) {
        ArmorStand current = this.currentTargetEgg;
        if (current != null && hatchlings.contains(current) && eggScanner.computeShotsRemaining(current) > 0) {
            return current;
        }

        List<ArmorStand> needingShots = new ArrayList<>();
        for (Object item : hatchlings) {
            ArmorStand stand = (ArmorStand) item;
            if (eggScanner.computeShotsRemaining(stand) > 0) {
                needingShots.add(stand);
            }
        }

        Iterator<ArmorStand> iterator = needingShots.iterator();
        if (!iterator.hasNext()) {
            return null;
        }
        ArmorStand closestAim = iterator.next();
        float bestAimDist = computeEggAimDistance(closestAim);
        while (iterator.hasNext()) {
            ArmorStand candidate = iterator.next();
            float aimDist = computeEggAimDistance(candidate);
            if (Float.compare(bestAimDist, aimDist) > 0) {
                closestAim = candidate;
                bestAimDist = aimDist;
            }
        }
        return closestAim;
    }

    private float computeEggAimDistance(ArmorStand stand) {
        return Rotation.COMPANION.getRotationSecondary().computeDistance(
            Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, stand.getEyePosition(), null, 2, null)
        );
    }

    private boolean strafeAtRingDistance(Vec3 center, List<?> secondarySpawnPoints) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double horizDist = WorldUtils.horizontalDistance(player.position(), center);
        float baseYaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, center, null, 2, null).getYaw();

        Float desiredBaseYaw;
        if (horizDist < 6.0) {
            desiredBaseYaw = baseYaw + 180.0F;
        } else if (horizDist > 8.0) {
            desiredBaseYaw = baseYaw;
        } else {
            desiredBaseYaw = null;
        }

        Float chosenYaw = findWalkableYaw(desiredBaseYaw, secondarySpawnPoints);
        if (chosenYaw == null) {
            this.keyMovement.releaseMovementKeys(true);
            return false;
        }
        KeyMovementController.moveAlongYawDefault(this.keyMovement, chosenYaw, player.getYRot(), false, false, false, 12, null);
        return true;
    }

    private Float findWalkableYaw(Float baseYaw, List<?> secondarySpawnPoints) {
        if (baseYaw == null) {
            return null;
        }
        for (float offset : STRAFE_YAW_OFFSETS) {
            float candidateYaw = baseYaw + offset;
            if (isSafeMovementYaw(candidateYaw, secondarySpawnPoints)) {
                return candidateYaw;
            }
        }
        return null;
    }

    private boolean isSafeMovementYaw(float yaw, List<?> secondarySpawnPoints) {
        Pair result = JumpTrajectorySimulator.invokeWithDefaultsPrimary(
            JumpTrajectorySimulator.INSTANCE,
            yaw,
            0.0,
            false,
            0,
            0.0,
            0,
            null,
            122,
            null
        );
        boolean walkable = (Boolean) result.component1();
        if (!walkable) {
            return false;
        }
        Vec3 landingPos = (Vec3) result.component2();
        for (Object item : secondarySpawnPoints) {
            if (((SpatialRegion) item).containsPoint(landingPos)) {
                return false;
            }
        }
        return true;
    }
}
