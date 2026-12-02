package zip.nebula.client.feature.combat.weapons.ballistics;

import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.random.Random;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BowExecutionHelper {

    private BowExecutionHelper() {
    }

    public static void resetBowStrategy(BowWeaponHandler handler) {
        handler.entityPathTarget = null;
        handler.lastMoveDebugKey = null;
        handler.lastFireDebugKey = null;
        handler.cachedStandSpot = null;
        handler.cachedStandTarget = null;
        handler.cachedStandTick = Integer.MIN_VALUE;
        handler.clickScheduler.reset();
        BowWeaponHandler.releaseUseKeyDefault(handler, true, 0, null);
        handler.alternateToLeftClick = false;
        handler.motionTracker = null;
        handler.desiredAimOffset = null;
        handler.smoothedAimOffset = null;
        handler.cachedSolution = null;
        handler.ticksWithoutShot = 0;
        handler.standingInPosition = false;
        handler.keepAimingTicks = 0;
        handler.blacklistedAreas = CollectionsKt.emptyList();
        handler.clearPositionBlacklist();
        handler.collisionTicks = 0;
        handler.usingPathfinder = true;
        handler.wasMovingMode = false;
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
    }

    public static String formatMissLog(
        BowWeaponHandler.ShotSolution shotSolution,
        boolean useRightView,
        Rotation rightRotation,
        Rotation leftRotation
    ) {
        Rotation activeView = useRightView ? rightRotation : leftRotation;
        Rotation solvedRotation = shotSolution.getSolvedRotation();
        String angularOffset = solvedRotation != null
            ? NebulaRuntime.formatTextAlt(activeView.computeDistance(solvedRotation))
            : null;
        String outcome = shotSolution.isWillHit() ? "hits" : "misses";
        return "Holding fire: no arrow from the view hits, view " + angularOffset + "\u00b0 off the solved one, which " + outcome;
    }

    public static void emitBowLog(BowWeaponHandler handler, String key, boolean movementChannel, Function0 messageSupplier) {
        String previousKey = movementChannel ? handler.lastMoveDebugKey : handler.lastFireDebugKey;
        if (!Objects.equals(key, previousKey)) {
            if (movementChannel) {
                handler.lastMoveDebugKey = key;
            } else {
                handler.lastFireDebugKey = key;
            }
            NebulaChatLogger.logText("Bow", (String) messageSupplier.invoke());
        }
    }

    public static boolean isMotionTooUncertain(
        BowWeaponHandler handler,
        BowWeaponHandler.TargetMotionTracker tracker,
        double totalTicks
    ) {
        return !handler.settings.isExplosiveArrows() && tracker.getVelocityJitter() * totalTicks > 0.4;
    }

    public static boolean isShotBlockedByOrb(BowWeaponHandler.ShotSolution shotSolution) {
        Rotation solvedRotation = shotSolution.getSolvedRotation();
        return solvedRotation != null
            && JumpTrajectorySimulator.INSTANCE.isPosition(MinecraftAccessor.getPlayer().getEyePosition(), solvedRotation);
    }

    public static void applyStationaryMode(
        BowWeaponHandler handler,
        BowWeaponHandler.ShotSolution shotSolution,
        FireVeilController.CombatSettings combatSettings
    ) {
        if (handler.wasMovingMode) {
            handler.wasMovingMode = false;
            handler.entityPathTarget = null;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
        }
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE,
            null,
            null,
            null,
            null,
            null,
            (Boolean) handler.settings.getShouldSneak().invoke(),
            null,
            95,
            null
        );
        if (handler.settings.isDontCountLos()
            || shotSolution.isWillHit()
            || handler.ticksWithoutShot <= handler.maxNoShotGraceTicks) {
            applyAimToSolution(shotSolution, combatSettings);
        }
    }

    public static void applyStandingState(BowWeaponHandler handler, boolean shouldSneak) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        handler.usingPathfinder = false;
        handler.collisionTicks = 0;
        handler.entityPathTarget = null;
        handler.standingInPosition = true;
        applyStopAndSneak(shouldSneak);
    }

    public static void applyStopAndSneak(boolean shouldSneak) {
        MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE,
            null,
            null,
            null,
            null,
            null,
            shouldSneak,
            null,
            95,
            null
        );
    }

    public static void applyAimToSolution(
        BowWeaponHandler.ShotSolution shotSolution,
        FireVeilController.CombatSettings combatSettings
    ) {
        Vec3 worldAimPoint = shotSolution.getWorldAimPoint();
        if (worldAimPoint != null) {
            FireVeilController.INSTANCE.resolveAltActive(
                new PositionAim(worldAimPoint, shotSolution.getAimToleranceRadius()),
                FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null),
                shotSolution.isSnapRotation()
            );
        }
    }

    public static boolean stepHoldRightClick(BowWeaponHandler handler) {
        handler.releaseGraceTicks = Random.Default.nextInt(2, 7);
        if (!handler.holdingUseKey) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
            handler.holdingUseKey = true;
            handler.holdUseTicks = 0;
            return true;
        }
        handler.holdUseTicks++;
        return handler.holdUseTicks % 4 == 0;
    }
}
