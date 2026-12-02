package zip.nebula.client.feature.combat.bal;

import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.autonucleus.crystal.CrystalChamberDetector;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.mining.HeatManagementTask;
import zip.nebula.client.feature.slayer.VoidgloomSummonController;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BalCombatController {
    private BalCombatController() {
    }

    public static void tickWalkingPhase(BalBossFightTask task) {
        BlockPos currentSpot = BalBossFightTask.targetPos;
        if (currentSpot != null
            && BalArenaScanner.isSpotOccupiedByOtherPlayer(currentSpot)
            && !Objects.equals(MinecraftAccessor.getPlayer().blockPosition(), currentSpot)) {
            NebulaChatLogger.logText("Bal", "Someone stands on " + currentSpot.toShortString() + ", picking another block");
            if (BalBossFightTask.primaryActive) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }
            BalBossFightTask.primaryActive = false;
            BalBossFightTask.targetPos = null;
        }
        if (BalBossFightTask.primaryActive) {
            return;
        }
        CrystalChamberDetector.ChamberBox chamberBox = BalBossFightTask.activeMagmaCubeFilter;
        if (chamberBox == null) {
            BalArenaScanner.searchOrWalkToPedestal(task);
            return;
        }
        BlockPos shootSpot = BalBossFightTask.targetPos;
        if (shootSpot == null) {
            shootSpot = BalArenaScanner.selectPedestalShootSpot(chamberBox);
            if (shootSpot == null) {
                task.failWithReason("No free block on top of the Topaz pedestal to shoot Bal from.");
                return;
            }
        }
        if (BalArenaScanner.isStandingOnPedestal(chamberBox) && Objects.equals(MinecraftAccessor.getPlayer().blockPosition(), shootSpot)) {
            if (BalBossFightTask.lastTimestamp != 0L) {
                task.enterWaitingPhase();
            } else {
                task.checkMaintenanceOrWait();
            }
            return;
        }
        task.walkToPos(shootSpot, 0.3);
    }

    public static boolean triggerMaintenanceIfNeeded(BalBossFightTask task, BalBossFightTask.Settings settings) {
        ArrowQuiverRefillTask.Settings arrows = settings.getArrows();
        if (arrows != null) {
            Function1 failRef = err -> {
                task.failWithReason((String) err);
                return Unit.INSTANCE;
            };
            ArrowQuiverRefillTask.INSTANCE.canHandleSettings(
                ArrowQuiverRefillTask.Settings.copyWithDefaults(arrows, null, null, failRef, settings.getShortbowSlot(), false, 19, null)
            );
        }
        HeatManagementTask.Settings heat = settings.getHeat();
        if (heat != null && HeatManagementTask.INSTANCE.canHandleCount(heat.getHeatThreshold())) {
            HeatManagementTask.INSTANCE.executeNativeUnit(Unit.INSTANCE, heat);
        }
        if (!ArrowQuiverRefillTask.INSTANCE.isRunning() && !HeatManagementTask.INSTANCE.isRunning()) {
            return false;
        }
        task.setFightPhase(BalBossFightTask.FightPhase.COOLING);
        return true;
    }

    public static void tickWaitingPhase(BalBossFightTask task, BalBossFightTask.Settings settings) {
        if (BalArenaScanner.isKnockedOffPedestal()) {
            recoverFromKnockoff(task, settings);
            return;
        }
        LivingEntity target = BalArenaScanner.findActiveBalTarget(task);
        if (target != null) {
            engageBalTarget(task, target, settings);
            return;
        }
        if (settings.isEndOnSink() && BalBossFightTask.cachedActive) {
            onDefeatOrSinkTriggered(task);
            return;
        }
        CrystalChamberDetector.ChamberBox chamberBox = BalBossFightTask.activeMagmaCubeFilter;
        if (chamberBox == null) {
            return;
        }
        ensureIdlePedestalAim(chamberBox);
        if (BalBossFightTask.counter % 20 == 0 && triggerMaintenanceIfNeeded(task, settings)) {
            return;
        }
        long waitLimitMs = BalBossFightTask.currentLastTimestamp == BalBossFightTask.nextLastTimestamp ? 30000L : 90000L;
        if (System.currentTimeMillis() - BalBossFightTask.currentLastTimestamp < waitLimitMs) {
            return;
        }
        if (BalBossFightTask.targetActive) {
            task.failWithReason("Bal isn't respawning.");
        } else {
            BalBossFightTask.targetActive = true;
            NebulaChatLogger.processTextPrimary(
                "Bal",
                "Bal hasn't spawned for " + (waitLimitMs / 1000L) + "s, warping out of Khazad-d\u00fbm to reset it."
            );
            task.setFightPhase(BalBossFightTask.FightPhase.RECOVERING);
        }
    }

    private static void ensureIdlePedestalAim(CrystalChamberDetector.ChamberBox chamberBox) {
        if (BalBossFightTask.rotationHandle != null) {
            return;
        }
        Vec3 aimVec = BalArenaScanner.resolveBalAimCenter(chamberBox).add(
            Random.Default.nextDouble(-4.0, 4.0),
            3.0 + Random.Default.nextDouble(4.0),
            Random.Default.nextDouble(-4.0, 4.0)
        );
        BalBossFightTask.rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new PositionAim(aimVec, 1.0),
            new AimSettings(false),
            false,
            4,
            null
        );
    }

    public static void engageBalTarget(BalBossFightTask task, LivingEntity target, BalBossFightTask.Settings settings) {
        if (target != BalBossFightTask.livingEntity) {
            BalBossFightTask.cachedActive = false;
        }
        if (BalBossFightTask.rotationHandle != null) {
            BalBossFightTask.rotationHandle.processTarget();
        }
        BalBossFightTask.rotationHandle = null;
        Integer cubeSize = target instanceof MagmaCube cube ? cube.getSize() : null;
        NebulaChatLogger.logText(
            "Bal",
            "Fighting " + target.getType().toShortString() + " #" + target.getId()
                + " size " + cubeSize + " at " + target.blockPosition().toShortString()
        );
        BalBossFightTask.livingEntity = target;
        BalBossFightTask.lastTimestamp = System.currentTimeMillis();
        BalBossFightTask.primaryLastTimestamp = 0L;
        BalBossFightTask.nextActive = false;
        if (shouldEnableWitherCloak(settings)) {
            startCloakToggle(task, true, settings, () -> enterShootingPhase(task, settings));
        } else {
            enterShootingPhase(task, settings);
        }
    }

    public static Unit enterShootingPhase(BalBossFightTask task, BalBossFightTask.Settings settings) {
        task.setFightPhase(BalBossFightTask.FightPhase.SHOOTING);
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, settings.getShortbowSlot(), settings.getOwner(), null, 4, null);
        return Unit.INSTANCE;
    }

    public static void tickShootingPhase(BalBossFightTask task, BalBossFightTask.Settings settings) {
        if (!(BalBossFightTask.livingEntity instanceof MagmaCube cube)) {
            return;
        }
        long nowMs = System.currentTimeMillis();
        trackCubeHurtFlash(task, cube, nowMs);
        if (cube.getSize() < BalBossFightTask.secondaryCounter) {
            NebulaChatLogger.logText(
                "Bal",
                "Bal shrinks (size " + BalBossFightTask.secondaryCounter + " to " + cube.getSize() + ") at "
                    + cube.blockPosition().toShortString() + ": defeated, hit this fight: " + BalBossFightTask.cachedActive
            );
            BalBossFightTask.cachedLastTimestamp = nowMs;
            onDefeatOrSinkTriggered(task);
            return;
        }
        BalBossFightTask.secondaryCounter = cube.getSize();
        if (!cube.isAlive() || cube.getSize() < 10) {
            NebulaChatLogger.logText("Bal", "Bal sank (size " + cube.getSize() + "), waiting for it to rise");
            stopShootingAndReleaseSlot(task, settings);
            disableCloakThenRun(task, settings, () -> {
                task.enterWaitingPhase();
                return Unit.INSTANCE;
            });
            return;
        }
        if (shouldEnableWitherCloak(settings)) {
            stopShootingAndReleaseSlot(task, settings);
            startCloakToggle(task, true, settings, () -> enterShootingPhase(task, settings));
            return;
        }
        maintainBowShooting(task, cube, settings);
    }

    private static void trackCubeHurtFlash(BalBossFightTask task, MagmaCube cube, long nowMs) {
        if (cube.hurtTime > 0) {
            if (BalBossFightTask.primaryLastTimestamp == 0L) {
                long secs = (nowMs - BalBossFightTask.lastTimestamp) / 1000L;
                NebulaChatLogger.logText("Bal", "Bal flashed from a hit " + secs + "s into the fight");
            }
            BalBossFightTask.primaryLastTimestamp = nowMs;
            return;
        }
        if (BalBossFightTask.primaryLastTimestamp == 0L
            && BalBossFightTask.cachedActive
            && !BalBossFightTask.nextActive
            && nowMs - BalBossFightTask.lastTimestamp > 5000L) {
            BalBossFightTask.nextActive = true;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            Vec3 eye = player != null ? player.getEyePosition() : null;
            Float yaw = player != null ? player.getYRot() : null;
            Float pitch = player != null ? player.getXRot() : null;
            NebulaChatLogger.logText(
                "Bal",
                "Firing without a hurt flash: " + task.getText()
                    + ", eye " + eye + ", view " + yaw + " " + pitch + ", Bal's box " + cube.getBoundingBox()
            );
        }
    }

    private static void maintainBowShooting(BalBossFightTask task, MagmaCube cube, BalBossFightTask.Settings settings) {
        if (FireVeilController.INSTANCE.isRunning()) {
            CombatTarget current = FireVeilController.INSTANCE.getFB();
            if ((current != null ? current.getTargetEntity() : null) == cube) {
                updateJumpSightlineCheck(cube);
                return;
            }
        }
        if (HotbarSlotStack.INSTANCE.isState()
            && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == settings.getShortbowSlot()) {
            startBowFireVeilCycle(task, cube);
        }
    }

    private static void updateJumpSightlineCheck(MagmaCube cube) {
        if (BalBossFightTask.counter % 20 != 0) {
            return;
        }
        CrystalChamberDetector.ChamberBox chamberBox = BalBossFightTask.activeMagmaCubeFilter;
        BlockPos spot = BalBossFightTask.targetPos;
        if (chamberBox == null || spot == null) {
            return;
        }
        boolean visibleStanding = BalArenaScanner.hasClearLineOfSight(
            chamberBox, Vec3.atBottomCenterOf(spot), 0.0, cube.position().add(0.0, 0.5, 0.0)
        );
        if (BalBossFightTask.active == visibleStanding) {
            String msg = visibleStanding
                ? "Bal is in sight standing, no more jumping"
                : "The box's edge is in the way standing, jumping while shooting";
            NebulaChatLogger.logText("Bal", msg);
        }
        BalBossFightTask.active = !visibleStanding;
    }

    private static void startBowFireVeilCycle(BalBossFightTask task, LivingEntity target) {
        boolean isTerminator = Objects.equals(
            SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem()), "TERMINATOR"
        );
        CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(target);
        BowWeaponHandler.BowWeaponSettings bowSettings = new BowWeaponHandler.BowWeaponSettings(
            0.0,
            0.0,
            (Function0) () -> !isTerminator,
            false,
            (Function0) () -> isTerminator,
            BowWeaponHandler.AimBodyPart.FEET,
            false,
            false,
            false,
            false,
            (Function0) () -> true,
            false,
            971,
            null
        );
        FireVeilController.CombatSettings combatSettings = new FireVeilController.CombatSettings(
            new BowWeaponHandler(bowSettings),
            true,
            () -> BalBossFightTask.cachedActive = true,
            () -> onDefeatOrSinkTriggered(task)
        );
        FireVeilController.INSTANCE.executeFireVeilCycle(combatTarget, combatSettings);
    }

    public static void recoverFromKnockoff(BalBossFightTask task, BalBossFightTask.Settings settings) {
        if (BalBossFightTask.pendingActive) {
            task.failWithReason("Knocked off the Topaz pedestal.");
            return;
        }
        BalBossFightTask.pendingActive = true;
        stopShootingAndReleaseSlot(task, settings);
        task.setFightPhase(BalBossFightTask.FightPhase.WALKING);
    }

    public static void onDefeatOrSinkTriggered(BalBossFightTask task) {
        BalBossFightTask.Settings settings = BalBossFightTask.settings;
        if (settings == null) {
            return;
        }
        BalBossFightTask.FightPhase phase = task.getFightPhase();
        if (phase != BalBossFightTask.FightPhase.SHOOTING
            && phase != BalBossFightTask.FightPhase.WAITING
            && phase != BalBossFightTask.FightPhase.CLOAKING) {
            return;
        }
        if (phase == BalBossFightTask.FightPhase.SHOOTING) {
            stopShootingAndReleaseSlot(task, settings);
        }
        disableCloakThenRun(task, settings, () -> completeOrAwaitNextFight(task, settings));
    }

    private static Unit completeOrAwaitNextFight(BalBossFightTask task, BalBossFightTask.Settings settings) {
        if (!BalBossFightTask.cachedActive) {
            NebulaChatLogger.logText("Bal", "Bal died without our hits, waiting for the next one");
            BalBossFightTask.livingEntity = null;
            task.checkMaintenanceOrWait();
            return Unit.INSTANCE;
        }
        BalBossFightTask.activeLastTimestamp = System.currentTimeMillis() - BalBossFightTask.lastTimestamp;
        Runnable doneCallback = settings.getCallback();
        task.stopTask();
        if (doneCallback != null) {
            doneCallback.run();
        }
        return Unit.INSTANCE;
    }

    public static void stopShootingAndReleaseSlot(BalBossFightTask task, BalBossFightTask.Settings settings) {
        task.stopFireVeilForCurrentTarget();
        HotbarSlotStack.INSTANCE.processCount(settings.getShortbowSlot(), settings.getOwner());
    }

    public static boolean shouldEnableWitherCloak(BalBossFightTask.Settings settings) {
        return settings.isWitherCloak()
            && !BalBossFightTask.latestActive
            && System.currentTimeMillis() >= BalBossFightTask.secondaryLastTimestamp;
    }

    public static void disableCloakThenRun(BalBossFightTask task, BalBossFightTask.Settings settings, Function0 after) {
        if (!BalBossFightTask.latestActive && task.getFightPhase() != BalBossFightTask.FightPhase.CLOAKING) {
            after.invoke();
        } else {
            startCloakToggle(task, false, settings, after);
        }
    }

    public static void startCloakToggle(
        BalBossFightTask task,
        boolean desiredState,
        BalBossFightTask.Settings settings,
        Function0 after
    ) {
        BalBossFightTask.previousActive = desiredState;
        BalBossFightTask.currentCounter = 0;
        BalBossFightTask.actionCallback = after;
        task.setFightPhase(BalBossFightTask.FightPhase.CLOAKING);
        Integer cloakSlot = VoidgloomSummonController.INSTANCE.getWitherCloak();
        if (cloakSlot != null) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, cloakSlot, settings.getOwner() + " Veil", null, 4, null);
        }
    }

    public static void tickCloakingPhase(BalBossFightTask.Settings settings) {
        Integer cloakSlot = VoidgloomSummonController.INSTANCE.getWitherCloak();
        boolean exhaustedClicks = BalBossFightTask.currentCounter >= 3 && BalBossFightTask.counter >= BalBossFightTask.primaryCounter;
        if (BalBossFightTask.latestActive != BalBossFightTask.previousActive && cloakSlot != null && !exhaustedClicks) {
            if (BalBossFightTask.counter >= BalBossFightTask.primaryCounter
                && BalBossFightTask.currentCounter < 3
                && HotbarSlotStack.INSTANCE.isState()
                && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == cloakSlot) {
                BalBossFightTask.currentCounter++;
                BalBossFightTask.primaryCounter = BalBossFightTask.counter + 20;
                String dir = BalBossFightTask.previousActive ? "on" : "off";
                NebulaChatLogger.logText("Bal", "Creeper Veil click " + BalBossFightTask.currentCounter + ", turning it " + dir);
                InputController.INSTANCE.rightClick();
            }
            return;
        }
        if (BalBossFightTask.latestActive != BalBossFightTask.previousActive) {
            String current = BalBossFightTask.latestActive ? "on" : "off";
            NebulaChatLogger.logText("Bal", "Creeper Veil stays " + current + " after " + BalBossFightTask.currentCounter + " clicks");
            if (BalBossFightTask.previousActive) {
                BalBossFightTask.secondaryLastTimestamp = Math.max(
                    BalBossFightTask.secondaryLastTimestamp, System.currentTimeMillis() + 10000L
                );
            }
        }
        HotbarSlotStack.INSTANCE.applyText(settings.getOwner() + " Veil");
        Function0 next = BalBossFightTask.actionCallback;
        BalBossFightTask.actionCallback = null;
        if (next != null) {
            next.invoke();
        }
    }
}
