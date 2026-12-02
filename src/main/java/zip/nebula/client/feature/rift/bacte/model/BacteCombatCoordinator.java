package zip.nebula.client.feature.rift.bacte.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.rift.BacteFootworkDriver;
import zip.nebula.client.feature.rift.BacteMacroFeature;
import zip.nebula.client.feature.rift.bacte.BacteArenaOrbitController;
import zip.nebula.client.feature.rift.bacte.BacteArenaOverlayFeature;
import zip.nebula.client.feature.rift.bacte.BacteBlasterTracker;
import zip.nebula.client.feature.rift.bacte.BacteFightTracker;
import zip.nebula.client.feature.rift.bacte.BacteGlobowlStriker;
import zip.nebula.client.feature.rift.bacte.BacteHazardEvaluator;
import zip.nebula.client.feature.rift.bacte.BacteMoveCandidate;
import zip.nebula.client.feature.rift.bacte.BacteSlimeAvoidance;
import zip.nebula.client.feature.rift.bacte.BacteSlimecopterTracker;
import zip.nebula.client.feature.rift.bacte.BacteTelegraphTracker;
import zip.nebula.client.feature.rift.bacte.BacteTuningConfig;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BacteCombatCoordinator {

    private BacteCombatCoordinator() {
    }

    public static AimSettings resolveRotationOptions(BacteMacroFeature feature) {
        return BacteMacroFeature.aimProfile.resolveRotationOptions(feature.getRotationSpeed().doubleValue());
    }

    public static AimSettings resolveFastRotationOptions(BacteMacroFeature feature) {
        return BacteMacroFeature.activeAimProfile.resolveRotationOptions(feature.getRotationSpeed().doubleValue());
    }

    public static void stopIgnoredCombatTarget() {
        BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(null);
        if (FireVeilController.INSTANCE.isRunning()) {
            FireVeilController.INSTANCE.stopTask();
        }
    }

    public static void applyMoveCandidate(BacteMacroFeature feature, BacteMoveCandidate candidate, boolean fastAim) {
        BacteFootworkDriver.INSTANCE.setBacteMoveCandidate(candidate);
        if (BacteMacroFeature.slime == null && candidate.getTargetPosition() != null) {
            AimSettings settings = fastAim ? resolveFastRotationOptions(feature) : resolveRotationOptions(feature);
            RotationController.invokeWithDefaults(
                RotationController.INSTANCE, new PositionAim(candidate.getTargetPosition(), 0.5), settings, false, 4, null
            );
        }
    }

    public static List buildOuterRingExclusionRegions() {
        double safeRadius = 23.3 - BacteHazardEvaluator.INSTANCE.getArenaEdgeMargin();
        double ringRadius = safeRadius + 40.0;
        Vec3 center = BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION();
        ArrayList regions = new ArrayList(24);
        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2.0) * (double) i / 24.0;
            Vec3 sphereCenter = new Vec3(center.x + Math.cos(angle) * ringRadius, 68.0, center.z + Math.sin(angle) * ringRadius);
            regions.add(new SpatialRegion.Sphere(sphereCenter, 40.0));
        }
        return regions;
    }

    public static List buildSpikeExclusionRegions(long tick) {
        double pad = 1.0;
        double minAge = 1.0 - BacteTuningConfig.INSTANCE.getSecondaryNestedState().getAlternateDistance();
        List regions = new ArrayList();
        for (Object item : BacteTelegraphTracker.INSTANCE.getItems()) {
            BacteTelegraphTracker.SpikeSquareGrid grid = (BacteTelegraphTracker.SpikeSquareGrid) item;
            long age = tick - grid.getLastTimestamp();
            if ((double) age >= minAge && age <= 80L) {
                AABB box = new AABB(
                    (double) grid.getCounter() - pad,
                    67.0,
                    (double) grid.getActiveCounter() - pad,
                    (double) grid.getCurrentCounter() + 1.0 + pad,
                    71.0,
                    (double) grid.getPrimaryCounter() + 1.0 + pad
                );
                regions.add(new SpatialRegion.Box(box));
            }
        }
        return regions;
    }

    public static List buildSliceExclusionRegions() {
        BacteTelegraphTracker.SafeSliceSector sector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
        if (sector == null) {
            return CollectionsKt.emptyList();
        }
        Vec3 center = BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION();
        double minY = 66.0;
        double maxY = 74.0;
        double span = 60.0;
        double pad = 0.8;
        List boxes = CollectionsKt.createListBuilder();
        if (sector.getThreshold() > center.x - span) {
            boxes.add(new AABB(center.x - span, minY, center.z - span, sector.getThreshold() + pad, maxY, center.z + span));
        }
        if (sector.getCurrentThreshold() < center.x + span) {
            boxes.add(new AABB(sector.getCurrentThreshold() - pad, minY, center.z - span, center.x + span, maxY, center.z + span));
        }
        if (sector.getActiveThreshold() > center.z - span) {
            boxes.add(new AABB(center.x - span, minY, center.z - span, center.x + span, maxY, sector.getActiveThreshold() + pad));
        }
        if (sector.getPrimaryThreshold() < center.z + span) {
            boxes.add(new AABB(center.x - span, minY, sector.getPrimaryThreshold() - pad, center.x + span, maxY, center.z + span));
        }
        Iterable built = CollectionsKt.build(boxes);
        Collection regions = new ArrayList(CollectionsKt.collectionSizeOrDefault(built, 10));
        for (Object item : built) {
            regions.add(new SpatialRegion.Box((AABB) item));
        }
        return (List) regions;
    }

    public static FireVeilController.CombatSettings createCombatSettings(BacteMacroFeature feature, boolean bossTarget) {
        List exclusions = bossTarget
            ? CollectionsKt.plus(
                CollectionsKt.plus(
                    buildSpikeExclusionRegions(BacteArenaOverlayFeature.INSTANCE.getLastTimestamp()),
                    buildOuterRingExclusionRegions()
                ),
                buildSliceExclusionRegions()
            )
            : CollectionsKt.emptyList();
        RotationSettings rotationSettings = new RotationSettings(
            feature.getRotationSpeed().doubleValue(), true, false, null, null, null, null, 124, null
        );
        return new FireVeilController.CombatSettings(
            BacteMacroFeature.combatHelper,
            !bossTarget,
            rotationSettings,
            exclusions,
            BacteCombatCoordinator::logCombatGaveUp
        );
    }

    public static void logCombatGaveUp() {
        long tick = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
        if (tick - BacteMacroFeature.secondaryLastTimestamp >= 40L) {
            BacteMacroFeature.secondaryLastTimestamp = tick;
            NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Combat gave up on the target");
        }
    }

    public static LivingEntity findNearestValidBlobbercyst(BacteMacroFeature feature) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        RemotePlayer best = null;
        float bestDist = Float.MAX_VALUE;
        for (Object item : BacteFightTracker.INSTANCE.getBlobbercysts()) {
            RemotePlayer blob = (RemotePlayer) item;
            if (!feature.isLivingEntity(blob) || !feature.hasLivingEntity(blob)) {
                continue;
            }
            float dist = blob.distanceTo(player);
            if (dist < bestDist) {
                bestDist = dist;
                best = blob;
            }
        }
        return best;
    }

    public static boolean tryAttackBlockingSlime(BacteMacroFeature feature, long tick) {
        Slime blockingSlime = BacteMacroFeature.slime;
        LivingEntity targetEntity = BacteMacroFeature.livingEntity;
        if (blockingSlime == null || targetEntity == null) {
            return false;
        }
        BacteMacroFeature.rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new PositionAim(computeSlimeInterceptAimPoint(blockingSlime, targetEntity)),
            resolveRotationOptions(feature),
            false,
            4,
            null
        );
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (!(hitResult instanceof EntityHitResult entityHit) || entityHit.getEntity() != blockingSlime) {
            return true;
        }
        if (tick - BacteMacroFeature.pendingLastTimestamp >= 10L) {
            Long lastHitTick = BacteFightTracker.INSTANCE.getLastHitTick(blockingSlime.getId());
            boolean recentlyHit = lastHitTick != null && tick - lastHitTick < 10L;
            if (!recentlyHit) {
                BacteMacroFeature.pendingLastTimestamp = tick;
                InputController.INSTANCE.leftClick();
            }
        }
        return true;
    }

    public static void handleBacteBossPhase(BacteMacroFeature feature, long tick) {
        BacteHazardEvaluator.INSTANCE.setFeedingMode(false);
        BacteGlobowlStriker.INSTANCE.updateGlobowlStriker();
        Slime bossEntity = BacteFightTracker.INSTANCE.getBossEntity();
        if ((BacteFightTracker.INSTANCE.isBossVulnerable() || BacteFightTracker.INSTANCE.isBossShrinking())
            && bossEntity != null
            && feature.isLivingEntity(bossEntity)) {
            BacteMacroFeature.starting = BacteFightTracker.INSTANCE.isBossVulnerable()
                ? "Hitting the vulnerable Bacte"
                : "Closing in on the shrinking Bacte";
            BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(bossEntity);
            FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(bossEntity), createCombatSettings(feature, true));
            return;
        }
        stopIgnoredCombatTarget();
        BacteMacroFeature.starting = BacteBlasterTracker.INSTANCE.isCurrentActive()
            ? "Blaster empty, waiting"
            : "Blasting the tentacles";
        BacteBlasterTracker.INSTANCE.canAimSettings(tick, resolveRotationOptions(feature));
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 orbitPos = BacteArenaOrbitController.INSTANCE.resolvePositionAlt(
            BacteArenaOrbitController.INSTANCE.computePosition(player.getX(), player.getZ(), 8.0)
        );
        BacteFootworkDriver.INSTANCE.setComponent(computeDirectControlsToward(orbitPos));
    }

    public static void engageLivingEntity(BacteMacroFeature feature, LivingEntity target, String statusText) {
        BacteMacroFeature.starting = statusText;
        BacteHazardEvaluator.INSTANCE.setFeedingMode(false);
        BacteGlobowlStriker.INSTANCE.updateGlobowlStriker();
        BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(target);
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 center = target.getBoundingBox().getCenter();
        boolean canStepDirect = BacteFootworkDriver.INSTANCE.canPosition(center);
        boolean farAway = target.getBoundingBox().distanceToSqr(player.getEyePosition()) > 36.0;
        Slime blockingSlime = !canStepDirect && target != BacteFightTracker.INSTANCE.getBossEntity()
            ? feature.resolveSlime(target)
            : null;
        BacteMacroFeature.activeSlime = blockingSlime;
        if (blockingSlime != null) {
            BacteMacroFeature.starting = "Hitting Globowls out of the way to the Blobbercyst";
            BacteMacroFeature.slime = blockingSlime;
            BacteMacroFeature.livingEntity = target;
            BacteArenaOrbitController.INSTANCE.setTargetPosition(computeSlimeInterceptAimPoint(blockingSlime, target));
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        applyEngagementMovement(target, player, center, canStepDirect, farAway);
        applyEngagementCombatOrAim(feature, target, center, blockingSlime, farAway);
    }

    private static void applyEngagementMovement(
        LivingEntity target,
        LocalPlayer player,
        Vec3 center,
        boolean canStepDirect,
        boolean farAway
    ) {
        boolean withinCloseRange = target.getBoundingBox().distanceToSqr(player.getEyePosition()) <= 20.25;
        if (canStepDirect) {
            BacteFootworkDriver.INSTANCE.setPosition(center);
        } else if (farAway) {
            BacteSlimeAvoidance.handleBacteSlimeAvoidance(BacteSlimeAvoidance.INSTANCE, player.position(), false, false, 6, null);
            BacteMoveCandidate candidate = BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidateAlt(
                target,
                BacteSlimeAvoidance.INSTANCE.resolvePositionDirect(BacteSlimeAvoidance.INSTANCE.resolvePositionSafe(target.position()))
            );
            BacteFootworkDriver.handleBacteFootworkDriver(BacteFootworkDriver.INSTANCE, candidate, false, 2, null);
        } else {
            BacteMoveCandidate candidate = target == BacteFightTracker.INSTANCE.getBossEntity()
                ? BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidateAlt(target)
                : BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidateNow(target);
            BacteFootworkDriver.INSTANCE.handleBacteMoveCandidate(candidate, !withinCloseRange);
        }
    }

    private static void applyEngagementCombatOrAim(
        BacteMacroFeature feature,
        LivingEntity target,
        Vec3 center,
        Slime blockingSlime,
        boolean farAway
    ) {
        if (blockingSlime != null) {
            stopIgnoredCombatTarget();
            BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(target);
        } else if (!farAway) {
            FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(target), createCombatSettings(feature, false));
        } else {
            stopIgnoredCombatTarget();
            BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(target);
            if (BacteMacroFeature.slime == null) {
                RotationController.invokeWithDefaults(
                    RotationController.INSTANCE, new PositionAim(center, 0.5), resolveRotationOptions(feature), false, 4, null
                );
            }
        }
    }

    public static WalkPathExecutor.Controls computeDirectControlsToward(Vec3 targetVec) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double dx = targetVec.x - player.getX();
        double dz = targetVec.z - player.getZ();
        if (Math.hypot(dx, dz) < 2.0) {
            return new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        }
        double yawRad = Math.toRadians((double) player.getYRot());
        Iterator it = BacteMacroFeature.ITEMS.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        Pair bestPair = (Pair) it.next();
        double bestScore = scoreControlPair(bestPair, yawRad, dx, dz);
        while (it.hasNext()) {
            Pair candidate = (Pair) it.next();
            double score = scoreControlPair(candidate, yawRad, dx, dz);
            if (score > bestScore) {
                bestScore = score;
                bestPair = candidate;
            }
        }
        return new WalkPathExecutor.Controls(((Number) bestPair.component1()).intValue(), ((Number) bestPair.component2()).intValue());
    }

    private static double scoreControlPair(Pair pair, double yawRad, double dx, double dz) {
        int forward = ((Number) pair.component1()).intValue();
        int strafe = ((Number) pair.component2()).intValue();
        double worldX = (double) (-forward) * Math.sin(yawRad) + (double) strafe * Math.cos(yawRad);
        double worldZ = (double) forward * Math.cos(yawRad) + (double) strafe * Math.sin(yawRad);
        return (worldX * dx + worldZ * dz) / Math.hypot(worldX, worldZ);
    }

    public static Vec3 computeSlimeInterceptAimPoint(Slime slime, LivingEntity behindTarget) {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        AABB box = slime.getBoundingBox();
        double dx = behindTarget.getX() - eyePos.x;
        double dz = behindTarget.getZ() - eyePos.z;
        double length = Math.hypot(dx, dz);
        double proj = ((slime.getX() - eyePos.x) * dx + (slime.getZ() - eyePos.z) * dz) / length;
        double clampedX = RangesKt.coerceIn(eyePos.x + dx / length * proj, box.minX + 0.15, box.maxX - 0.15);
        double clampedZ = RangesKt.coerceIn(eyePos.z + dz / length * proj, box.minZ + 0.15, box.maxZ - 0.15);
        return new Vec3(clampedX, (box.minY + box.maxY) / 2.0, clampedZ);
    }

    public static boolean tryStrikeGlobowlTargets(BacteMacroFeature feature, List targets, long tick) {
        BacteHazardEvaluator.INSTANCE.setFeedingMode(true);
        BacteMacroFeature.cachedActive = false;
        BacteSlimeAvoidance.handleBacteSlimeAvoidance(
            BacteSlimeAvoidance.INSTANCE,
            MinecraftAccessor.getPlayer().position(),
            !BacteArenaOrbitController.INSTANCE.isActive(),
            false,
            4,
            null
        );
        Vec3 cuePos = BacteGlobowlStriker.INSTANCE.resolvePosition(targets, tick);
        Slime targetSlime = BacteGlobowlStriker.INSTANCE.getSlime();
        if (cuePos == null || targetSlime == null) {
            BacteHazardEvaluator.INSTANCE.setFeedingMode(false);
            return false;
        }
        stopIgnoredCombatTarget();
        Vec3 nextWalkVec = BacteSlimeAvoidance.INSTANCE.resolvePositionDirect(cuePos);
        BacteMacroFeature.targetPosition = cuePos;
        List debugPath = BacteSlimeAvoidance.INSTANCE.collectItems(cuePos);
        BacteMacroFeature.items = debugPath != null ? debugPath : CollectionsKt.emptyList();
        BacteMacroFeature.cachedActive = BacteGlobowlStriker.INSTANCE.isGlobowlStriker(tick);
        BacteFootworkDriver.INSTANCE.setBacteMoveCandidateNow(
            BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidate(
                cuePos, nextWalkVec, targetSlime, BacteGlobowlStriker.INSTANCE.resolvePositionAlt(cuePos, nextWalkVec)
            )
        );
        BacteLeechAndStateHelper.tryLeechLongWalkToCue(feature, cuePos, tick);
        BacteLeechAndStateHelper.tryLeechPastBlockingGlobowls(feature, cuePos, targetSlime, tick);
        return true;
    }

    public static boolean tryStepOffSpikeSquare(BacteMacroFeature feature, boolean hasActiveStriker, List targets, long tick) {
        BacteTelegraphTracker.SpikeSquareGrid spikeGrid = BacteArenaOrbitController.INSTANCE.resolveComponent(hasActiveStriker);
        if (spikeGrid == null) {
            return false;
        }
        BacteMacroFeature.starting = "Stepping off a spike square";
        feature.updateBacteMacroLocal();
        BacteSlimeAvoidance.handleBacteSlimeAvoidance(
            BacteSlimeAvoidance.INSTANCE,
            MinecraftAccessor.getPlayer().position(),
            !BacteArenaOrbitController.INSTANCE.isActive(),
            false,
            4,
            null
        );
        Vec3 cuePos = BacteGlobowlStriker.INSTANCE.getPosition();
        if (cuePos == null && !targets.isEmpty()) {
            cuePos = BacteGlobowlStriker.INSTANCE.resolvePosition(targets, tick);
        }
        Vec3 safePos = BacteArenaOrbitController.INSTANCE.resolvePosition(spikeGrid, cuePos);
        applyMoveCandidate(
            feature,
            BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidateAlt(
                spikeGrid, safePos, BacteSlimeAvoidance.INSTANCE.resolvePositionDirect(safePos), cuePos != null
            ),
            false
        );
        return true;
    }

    public static boolean tryMoveToSafeSliceSector(BacteMacroFeature feature, long tick, boolean allowDelayForStrike) {
        BacteArenaOrbitController.INSTANCE.setActive(false);
        BacteTelegraphTracker.SafeSliceSector sector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
        Vec3 safePos = BacteArenaOrbitController.INSTANCE.getPosition();
        if (sector == null || safePos == null) {
            return false;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double directDist = Math.hypot(safePos.x - player.getX(), safePos.z - player.getZ());
        BacteSlimeAvoidance.handleBacteSlimeAvoidance(BacteSlimeAvoidance.INSTANCE, player.position(), false, false, 4, null);
        double walkTicks = BacteSlimeAvoidance.INSTANCE.resolvePositionNow(safePos) / 0.25;
        double availableTicks = (double) (sector.getActiveLastTimestamp() - tick) - BacteSlimecopterTracker.INSTANCE.getDistance();
        if (allowDelayForStrike && availableTicks > walkTicks + 25.0) {
            BacteArenaOrbitController.INSTANCE.setActive(true);
            return false;
        }
        BacteMacroFeature.starting = "Getting into the safe area of the slice";
        feature.updateBacteMacroLocal();
        boolean urgent = availableTicks < walkTicks + 15.0;
        boolean leechingToSlice = feature.isSafeSliceSector(sector, safePos, directDist, urgent, tick);
        BacteHazardEvaluator.INSTANCE.setIgnoreSlimecopterAndMinions(urgent && !leechingToSlice);
        if (BacteHazardEvaluator.INSTANCE.isIgnoreSlimecopterAndMinions()) {
            Long lastLoggedSlice = BacteMacroFeature.activeTimestamp;
            if (lastLoggedSlice == null || lastLoggedSlice != sector.getLastTimestamp()) {
                BacteMacroFeature.activeTimestamp = sector.getLastTimestamp();
                NebulaChatLogger.logText(
                    feature.getMacroName(),
                    "The slice cuts in " + (int) availableTicks + "t, " + (int) walkTicks + "t around the slimes and no leech, going through the Globowls"
                );
            }
            BacteSlimeAvoidance.INSTANCE.resetPosition(player.position(), false, true);
        }
        applyMoveCandidate(
            feature,
            BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidateNow(
                safePos, BacteSlimeAvoidance.INSTANCE.resolvePositionDirect(safePos)
            ),
            false
        );
        return true;
    }
}
