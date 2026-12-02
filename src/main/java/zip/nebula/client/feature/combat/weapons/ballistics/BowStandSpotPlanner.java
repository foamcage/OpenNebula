package zip.nebula.client.feature.combat.weapons.ballistics;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.random.Random;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class BowStandSpotPlanner {

    private static final Comparator<ScoredStandSpot> SPOT_COST_ASCENDING = (left, right) ->
        ComparisonsKt.compareValues(left.getCost(), right.getCost());

    private BowStandSpotPlanner() {
    }

    public static Vec3 computeEntityAimPoint(BowWeaponHandler handler, LivingEntity entity) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 targetPos = entity.position();
        double eyeHeight = player.getEyeHeight();
        double arrowSpeed = BowStats.COMPANION.resolveBowStatsForLabel(handler.resolveHeldWeaponId()).getSpeed();
        AABB boundingBox = entity.getBoundingBox();

        Vec3 aimOffset = handler.desiredAimOffset != null
            ? handler.desiredAimOffset
            : new Vec3(0.0, (double) entity.getBbHeight() * 0.6, 0.0);
        Vec3 targetAimPoint = targetPos.add(aimOffset);

        List<Double> ringRadii = generateRingRadii(handler);
        List<ScoredStandSpot> rawSpots = collectCandidateStandSpots(handler, player, entity, ringRadii);
        if (rawSpots.size() > 1) {
            CollectionsKt.sortWith(rawSpots, SPOT_COST_ASCENDING);
        }

        ScoredStandSpot bestAnyVisibility = null;
        ScoredStandSpot bestFullVisibility = null;

        for (ScoredStandSpot candidate : rawSpots) {
            Double cutoff = resolvePruningCutoff(handler.settings.isPreferFullVisibility(), bestFullVisibility, bestAnyVisibility);
            if (cutoff != null && candidate.getCost() >= cutoff) {
                break;
            }
            if (!canShootTargetFromSpot(handler, candidate.getPosition(), eyeHeight, arrowSpeed, targetAimPoint, boundingBox)) {
                continue;
            }

            double neighborPenalty = handler.checkAdjacentStandableNeighbor(candidate.getPosition()) ? 0.0 : 140.0;
            double adjustedCost = candidate.getCost() + neighborPenalty;
            if (bestAnyVisibility == null || adjustedCost < bestAnyVisibility.getCost()) {
                bestAnyVisibility = new ScoredStandSpot(candidate.getPosition(), adjustedCost);
            }

            Vec3 spotEye = candidate.getPosition().add(0.0, eyeHeight, 0.0);
            if (handler.settings.isPreferFullVisibility() && handler.checkFullBoxVisibility(spotEye, boundingBox.inflate(0.3))) {
                double fullVisCost = adjustedCost + Math.abs(candidate.getPosition().y - player.getY()) * 12.5;
                if (bestFullVisibility == null || fullVisCost < bestFullVisibility.getCost()) {
                    bestFullVisibility = new ScoredStandSpot(candidate.getPosition(), fullVisCost);
                }
            }
        }

        ScoredStandSpot chosen = bestFullVisibility != null ? bestFullVisibility : bestAnyVisibility;
        return chosen != null ? chosen.getPosition() : null;
    }

    private static Double resolvePruningCutoff(
        boolean preferFullVisibility,
        ScoredStandSpot bestFullVisibility,
        ScoredStandSpot bestAnyVisibility
    ) {
        if (preferFullVisibility) {
            return bestFullVisibility != null ? bestFullVisibility.getCost() : null;
        }
        return bestAnyVisibility != null ? bestAnyVisibility.getCost() : null;
    }

    private static boolean canShootTargetFromSpot(
        BowWeaponHandler handler,
        Vec3 spotPos,
        double eyeHeight,
        double arrowSpeed,
        Vec3 targetAimPoint,
        AABB targetBox
    ) {
        Vec3 spotEye = spotPos.add(0.0, eyeHeight, 0.0);
        Vec3 spawnOrigin = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(spotEye);
        BowTrajectorySolver.AimSolution aimSolution = BowTrajectorySolver.INSTANCE.solveLeadingAim(
            spawnOrigin,
            arrowSpeed,
            flightTicksObj -> BowWeaponHandler.constantTargetPoint(targetAimPoint, KotlinReflectBridge.unboxDouble(flightTicksObj))
        );
        if (aimSolution == null) {
            return false;
        }
        return !JumpTrajectorySimulator.INSTANCE.isPosition(spotEye, aimSolution.getRotation())
            && BowWeaponHandler.landsOnBoxDefault(handler, spawnOrigin, aimSolution.getVelocity(), targetBox, 0.0, 8, null);
    }

    private static List<Double> generateRingRadii(BowWeaponHandler handler) {
        double minRange = handler.settings.getMinRange();
        double ringStep = (handler.settings.getWeaponRange() - minRange) / 3.0;
        if (ringStep <= 0.0) {
            return CollectionsKt.listOf(minRange);
        }
        return SequencesKt.toList(
            SequencesKt.takeWhile(
                SequencesKt.generateSequence(
                    minRange,
                    radiusObj -> BowWeaponHandler.stepRangeRing(ringStep, KotlinReflectBridge.unboxDouble(radiusObj))
                ),
                radiusObj -> BowWeaponHandler.isWithinMaxRange(handler, KotlinReflectBridge.unboxDouble(radiusObj))
            )
        );
    }

    private static List<ScoredStandSpot> collectCandidateStandSpots(
        BowWeaponHandler handler,
        LocalPlayer player,
        LivingEntity entity,
        List<Double> ringRadii
    ) {
        Vec3 playerPos = player.position();
        Vec3 targetPos = entity.position();
        double maxStepHeight = Math.max(MobHeadTextureUtil.resolveDistanceForPlayer(player), 3.0);
        boolean allowHighSpots = WorldUtils.horizontalDistance(playerPos, targetPos) > handler.settings.getWeaponRange()
            || targetPos.y - player.getY() > maxStepHeight;

        List<Double> distinctBaseHeights = collectDistinctBaseHeights(player, entity);
        List<ScoredStandSpot> spots = new ArrayList<>();

        for (double baseY : distinctBaseHeights) {
            for (double radius : ringRadii) {
                for (int sector = 0; sector < 24; sector++) {
                    double angle = (Math.PI * 2.0) * (double) sector / 24.0;
                    Vec3 probe = new Vec3(
                        targetPos.x + radius * Math.cos(angle),
                        baseY,
                        targetPos.z + radius * Math.sin(angle)
                    );
                    ScoredStandSpot scored = tryScoreProbeSpot(handler, player, playerPos, probe, maxStepHeight, allowHighSpots);
                    if (scored != null) {
                        spots.add(scored);
                    }
                }
            }
        }
        return spots;
    }

    private static List<Double> collectDistinctBaseHeights(LocalPlayer player, LivingEntity entity) {
        Double[] rawHeights = new Double[] {
            player.getY(),
            entity.position().y,
            MobHeadTextureUtil.resolveVecForEntity(entity).y
        };
        HashSet<Integer> seenBlockYs = new HashSet<>();
        List<Double> unique = new ArrayList<>();
        for (Double height : rawHeights) {
            if (seenBlockYs.add(height.intValue())) {
                unique.add(height);
            }
        }
        return unique;
    }

    private static ScoredStandSpot tryScoreProbeSpot(
        BowWeaponHandler handler,
        LocalPlayer player,
        Vec3 playerPos,
        Vec3 probe,
        double maxStepHeight,
        boolean allowHighSpots
    ) {
        Vec3 standPos = handler.resolveStandPosition(probe);
        if (standPos == null || handler.isPositionBlacklisted(standPos)) {
            return null;
        }
        if (isPointInBlacklistedRegions(handler.blacklistedAreas, standPos)) {
            return null;
        }
        if (!allowHighSpots && standPos.y - player.getY() > maxStepHeight) {
            return null;
        }

        double cost = WorldUtils.horizontalDistance(standPos, playerPos) * 2.0 + Math.abs(standPos.y - player.getY()) * 22.0;
        if (standPos.y > player.getY() + 0.75) {
            cost += 35.0;
        }
        if (standPos.y > player.getY() + maxStepHeight) {
            cost += 120.0;
        }
        return new ScoredStandSpot(standPos, cost);
    }

    public static boolean isPointInBlacklistedRegions(List blacklistedAreas, Vec3 point) {
        if (blacklistedAreas instanceof Collection && ((Collection) blacklistedAreas).isEmpty()) {
            return false;
        }
        for (Object item : blacklistedAreas) {
            SpatialRegion region = (SpatialRegion) item;
            if (region.containsPoint(point)) {
                return true;
            }
        }
        return false;
    }

    public static void beginEngagement(
        BowWeaponHandler handler,
        CombatTarget combatTarget,
        FireVeilController.CombatSettings combatSettings
    ) {
        handler.blacklistedAreas = combatSettings.getBlacklistedAreas();
        LivingEntity targetEntity = combatTarget.getTargetEntity();
        BowWeaponHandler.ShotSolution shotSolution = BowBallisticSolver.solveShotForEntity(handler, targetEntity);
        boolean blockedByOrb = BowExecutionHelper.isShotBlockedByOrb(shotSolution);
        boolean hasShotNow = handler.settings.isDontCountLos() || (shotSolution.isWillHit() && !blockedByOrb);

        if (hasShotNow) {
            handler.ticksWithoutShot = 0;
            handler.maxNoShotGraceTicks = Random.Default.nextInt(5, 13);
        } else {
            handler.ticksWithoutShot++;
        }

        if (combatSettings.isNoWalking()) {
            BowExecutionHelper.applyStationaryMode(handler, shotSolution, combatSettings);
            return;
        }

        runMovingEngagement(handler, targetEntity, shotSolution, combatSettings, blockedByOrb, hasShotNow);
    }

    private static void runMovingEngagement(
        BowWeaponHandler handler,
        LivingEntity targetEntity,
        BowWeaponHandler.ShotSolution shotSolution,
        FireVeilController.CombatSettings combatSettings,
        boolean blockedByOrb,
        boolean hasShotNow
    ) {
        handler.wasMovingMode = true;
        boolean shouldSneak = (Boolean) handler.settings.getShouldSneak().invoke();
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        double horizDist = WorldUtils.horizontalDistance(playerPos, targetEntity.position());
        boolean withinMaxRange = horizDist <= handler.settings.getWeaponRange();
        boolean insideMinRange = horizDist < handler.settings.getMinRange();
        boolean holdingPositionGrace = !hasShotNow
            && handler.standingInPosition
            && handler.ticksWithoutShot <= handler.maxNoShotGraceTicks;

        LivingEntity currentGoalEntity = handler.entityPathTarget != null ? (LivingEntity) handler.entityPathTarget.getEntity() : null;
        if (!Objects.equals(currentGoalEntity, targetEntity)) {
            handler.entityPathTarget = null;
        }

        String stateKey = shotSolution.isWillHit() + " " + blockedByOrb + " " + withinMaxRange + " "
            + insideMinRange + " " + handler.standingInPosition + " " + handler.usingPathfinder + " " + shouldSneak;
        BowExecutionHelper.emitBowLog(
            handler,
            stateKey,
            true,
            () -> BowWeaponHandler.formatMoveStateLog(shotSolution, blockedByOrb, horizDist, handler, shouldSneak)
        );

        if (blockedByOrb) {
            handler.usingPathfinder = true;
        }
        if ((hasShotNow || holdingPositionGrace) && withinMaxRange && !insideMinRange) {
            BowExecutionHelper.applyStandingState(handler, shouldSneak);
            BowExecutionHelper.applyAimToSolution(shotSolution, combatSettings);
            return;
        }
        if (hasShotNow && insideMinRange) {
            backAwayFromCloseTarget(handler, targetEntity, shotSolution, combatSettings, horizDist, shouldSneak);
            return;
        }
        repositionToStandSpot(handler, targetEntity, shotSolution, combatSettings, playerPos, withinMaxRange, shouldSneak);
    }

    private static void backAwayFromCloseTarget(
        BowWeaponHandler handler, LivingEntity targetEntity, BowWeaponHandler.ShotSolution shotSolution,
        FireVeilController.CombatSettings combatSettings, double horizDist, boolean shouldSneak
    ) {
        BowExecutionHelper.applyAimToSolution(shotSolution, combatSettings);
        float towardYaw = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION, targetEntity.position(), null, 2, null
        ).getYaw();
        float[] retreatYaws = new float[] { towardYaw + 180.0F, towardYaw - 90.0F, towardYaw + 90.0F };

        for (float retreatYaw : retreatYaws) {
            Pair simStep = JumpTrajectorySimulator.invokeWithDefaultsPrimary(
                JumpTrajectorySimulator.INSTANCE, retreatYaw, 0.75, false, 0, 0.0, 0, null, 124, null
            );
            Vec3 endPoint = (Vec3) simStep.getSecond();
            if ((Boolean) simStep.getFirst()
                && WorldUtils.horizontalDistance(endPoint, targetEntity.position()) > horizDist
                && !isPointInBlacklistedRegions(handler.blacklistedAreas, endPoint)) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                handler.entityPathTarget = null;
                handler.standingInPosition = false;
                MovementController.moveAlongYawDefault(
                    MovementController.INSTANCE, retreatYaw, MinecraftAccessor.getPlayer().getYRot(),
                    false, shouldSneak, !shouldSneak, 4, null
                );
                return;
            }
        }
        BowExecutionHelper.applyStandingState(handler, shouldSneak);
    }

    private static void repositionToStandSpot(
        BowWeaponHandler handler,
        LivingEntity targetEntity,
        BowWeaponHandler.ShotSolution shotSolution,
        FireVeilController.CombatSettings combatSettings,
        Vec3 playerPos,
        boolean withinMaxRange,
        boolean shouldSneak
    ) {
        handler.standingInPosition = false;
        boolean lostSight = !handler.settings.isDontCountLos()
            && !shotSolution.isWillHit()
            && !handler.checkDirectEyeLine(targetEntity);
        handler.keepAimingTicks = lostSight ? handler.keepAimingTicks - 1 : 10;
        boolean aimWhileMoving = handler.keepAimingTicks > 0;
        if (aimWhileMoving) {
            BowExecutionHelper.applyAimToSolution(shotSolution, combatSettings);
        }

        Vec3 standSpot = handler.obtainCachedStandSpot(targetEntity);
        if (standSpot != null && handler.entityPathTarget == null) {
            handler.entityPathTarget = handler.createEntityFollowGoal(
                targetEntity,
                entity -> BowWeaponHandler.resolveCachedStandSpot(handler, standSpot, (LivingEntity) entity)
            );
        }

        if (standSpot == null) {
            handleNoStandSpotFound(handler, combatSettings, shouldSneak);
            return;
        }

        Vec3 goalSpot = handler.entityPathTarget != null && handler.entityPathTarget.getTargetPosition() != null
            ? handler.entityPathTarget.getTargetPosition()
            : standSpot;
        double outerTolerance = handler.settings.isExplosiveArrows() ? 0.45 : 0.75;
        double innerTolerance = handler.settings.isExplosiveArrows() ? 0.12 : 0.35;

        if (playerPos.distanceTo(goalSpot) <= outerTolerance) {
            settleIntoStandSpot(handler, shotSolution, combatSettings, playerPos, goalSpot, innerTolerance, shouldSneak);
            return;
        }
        navigateTowardStandSpot(handler, combatSettings, goalSpot, outerTolerance, withinMaxRange, shouldSneak, aimWhileMoving);
    }

    private static void handleNoStandSpotFound(
        BowWeaponHandler handler,
        FireVeilController.CombatSettings combatSettings,
        boolean shouldSneak
    ) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        BowExecutionHelper.applyStopAndSneak(shouldSneak);
        handler.entityPathTarget = null;
        BowExecutionHelper.emitBowLog(handler, "no spot", true, BowWeaponHandler::formatNoSpotLog);
        Runnable failCallback = combatSettings.getFailCallback();
        if (failCallback != null) {
            failCallback.run();
        }
    }

    private static void settleIntoStandSpot(
        BowWeaponHandler handler,
        BowWeaponHandler.ShotSolution shotSolution,
        FireVeilController.CombatSettings combatSettings,
        Vec3 playerPos,
        Vec3 goalSpot,
        double innerTolerance,
        boolean shouldSneak
    ) {
        BowExecutionHelper.applyAimToSolution(shotSolution, combatSettings);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (playerPos.distanceTo(goalSpot) > innerTolerance) {
            float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, goalSpot, null, 2, null).getYaw();
            MovementController.moveAlongYawDefault(
                MovementController.INSTANCE,
                yaw,
                MinecraftAccessor.getPlayer().getYRot(),
                false,
                shouldSneak,
                false,
                4,
                null
            );
            return;
        }

        handler.blacklistPosition(goalSpot);
        handler.cachedStandTick = Integer.MIN_VALUE;
        handler.entityPathTarget = null;
        handler.usingPathfinder = true;
        BowExecutionHelper.applyStopAndSneak(shouldSneak);
        handler.collisionTicks = 0;
    }

    private static void navigateTowardStandSpot(
        BowWeaponHandler handler, FireVeilController.CombatSettings combatSettings,
        Vec3 goalSpot, double arrivalRadius, boolean withinMaxRange, boolean shouldSneak, boolean aimWhileMoving
    ) {
        if (!handler.usingPathfinder && withinMaxRange) {
            float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, goalSpot, null, 2, null).getYaw();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MovementController.moveAlongYawDefault(
                MovementController.INSTANCE, yaw, MinecraftAccessor.getPlayer().getYRot(),
                false, shouldSneak, !shouldSneak, 4, null
            );
            handler.collisionTicks = MinecraftAccessor.getPlayer().horizontalCollision ? handler.collisionTicks + 1 : 0;
            boolean stepClear = JumpTrajectorySimulator.invokeWithDefaults(
                JumpTrajectorySimulator.INSTANCE, yaw, 0.0, false, 0, 0.0, 0, null, 126, null
            );
            if (handler.collisionTicks > 5 || !stepClear) {
                handler.usingPathfinder = true;
                handler.collisionTicks = 0;
            }
            return;
        }

        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE, handler.entityPathTarget, null,
            handler.createPathOptions(combatSettings, arrivalRadius, shouldSneak, aimWhileMoving, () -> BowWeaponHandler.clearPathfinderFlag(handler)),
            null, 10, null
        );
    }

    public static boolean tickEngagement(
        BowWeaponHandler handler,
        CombatTarget combatTarget,
        FireVeilController.CombatSettings combatSettings
    ) {
        LivingEntity targetEntity = combatTarget.getTargetEntity();
        BowWeaponHandler.ShotSolution shotSolution = BowBallisticSolver.solveShotForEntity(handler, targetEntity);
        boolean allowRight = (Boolean) handler.settings.getUseRightClick().invoke();
        boolean allowLeft = (Boolean) handler.settings.getUseLeftClick().invoke();
        boolean orbBlocking = JumpTrajectorySimulator.INSTANCE.isStatePrimary();
        BowWeaponHandler.TargetMotionTracker tracker = handler.obtainMotionTracker(targetEntity);
        boolean uncertainMotion = BowExecutionHelper.isMotionTooUncertain(
            handler, tracker, shotSolution.getLeadTicks() + shotSolution.getFlightTicks()
        );

        Rotation rightViewRot = Rotation.COMPANION.resolveRotationAlt(MinecraftAccessor.getPlayer());
        Rotation leftViewRot = Rotation.COMPANION.resolveRotation(MinecraftAccessor.getPlayer());
        boolean explosivePointBlank = handler.settings.isPointBlank()
            && handler.settings.isExplosiveArrows()
            && MinecraftAccessor.getPlayer().getEyePosition().distanceTo(targetEntity.position()) <= 3.0;

        boolean canRight = allowRight && !orbBlocking && !uncertainMotion
            && (explosivePointBlank || handler.checkCurrentAimHits(targetEntity, rightViewRot));
        boolean canLeft = allowLeft && !orbBlocking && !uncertainMotion
            && (explosivePointBlank || handler.checkCurrentAimHits(targetEntity, leftViewRot));
        if (canLeft && MinecraftAccessor.getInstance().hitResult instanceof EntityHitResult && canRight) {
            canLeft = false;
        }
        if (!canRight) {
            BowWeaponHandler.releaseUseKeyDefault(handler, false, 1, null);
        }

        boolean fired = dispatchFireClicks(handler, canRight, canLeft);
        if (fired) {
            BowExecutionHelper.emitBowLog(handler, "firing", false, BowWeaponHandler::formatFiringLog);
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

        logHoldingFireReason(handler, shotSolution, tracker, allowRight, canRight, canLeft, uncertainMotion, rightViewRot, leftViewRot);
        return false;
    }

    private static boolean dispatchFireClicks(BowWeaponHandler handler, boolean canRight, boolean canLeft) {
        boolean fired = false;
        if (canRight && handler.settings.isHoldRightClick() && BowExecutionHelper.stepHoldRightClick(handler)) {
            fired = true;
        }

        boolean tapRight = canRight && !handler.settings.isHoldRightClick();
        if (!tapRight && !canLeft) {
            handler.clickScheduler.chargeAccumulator();
            return fired;
        }

        boolean fireLeft = canLeft && (!tapRight || handler.alternateToLeftClick);
        int clickCount = handler.clickScheduler.pollClickCount();
        for (int i = 0; i < clickCount; i++) {
            if (fireLeft) {
                InputController.INSTANCE.leftClick();
            } else {
                InputController.INSTANCE.rightClick();
            }
        }
        if (clickCount > 0) {
            fired = true;
            if (tapRight && canLeft) {
                handler.alternateToLeftClick = !fireLeft;
            }
        }
        return fired;
    }

    private static void logHoldingFireReason(
        BowWeaponHandler handler,
        BowWeaponHandler.ShotSolution shotSolution,
        BowWeaponHandler.TargetMotionTracker tracker,
        boolean allowRight,
        boolean canRight,
        boolean canLeft,
        boolean uncertainMotion,
        Rotation rightViewRot,
        Rotation leftViewRot
    ) {
        if (canRight || canLeft) {
            BowExecutionHelper.emitBowLog(handler, "waiting", false, BowWeaponHandler::formatWaitingLog);
        } else if (uncertainMotion) {
            BowExecutionHelper.emitBowLog(handler, "unsure", false, () -> BowWeaponHandler.formatUnsureLog(tracker));
        } else {
            BowExecutionHelper.emitBowLog(
                handler,
                "miss " + shotSolution.isWillHit(),
                false,
                () -> BowWeaponHandler.formatMissLog(shotSolution, allowRight, rightViewRot, leftViewRot)
            );
        }
    }

    public record ScoredStandSpot(Vec3 position, double cost) {

        public Vec3 getPosition() {
            return this.position;
        }

        public double getCost() {
            return this.cost;
        }
    }
}
