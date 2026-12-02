package zip.nebula.client.feature.combat.weapons.melee;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.EntityCombatTarget;
import zip.nebula.client.feature.combat.weapons.MeleeBandEvaluator;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.MeleeMovementPlanner;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementInputTracker;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class MeleeSpotEvaluator {

    private static final Comparator<MeleeBandEvaluator.PositionEntry> BAND_SCORE_ASCENDING = (left, right) ->
        ComparisonsKt.compareValues(left.getPrimaryDistance(), right.getPrimaryDistance());

    private MeleeSpotEvaluator() {
    }

    public static List<String> buildBandDebugLines(MeleeCombatStrategy strategy, LivingEntity livingEntity) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return CollectionsKt.emptyList();
        }

        double reach = SkyBlockItemUtils.resolveEntries(player.getInventory().getSelectedItem());
        MeleeMovementPlanner.DistanceBand band = MeleeCombatStrategy.invokeWithDefaults(
            strategy, livingEntity, reach, false, false, 0.0, 16, null
        );
        EntityCombatTarget entityTarget = CombatTargetExtensions.asCombatTarget(livingEntity);
        Vec3 targetPos = livingEntity.position();
        List candidates = MeleeCombatStrategy.invokeWithDefaults(
            strategy, livingEntity, entityTarget, targetPos, band, reach, 0.0, 32, null
        );
        MeleeBandEvaluator.PositionEntry picked = strategy.oOnQ.resolveItems(
            candidates, null, MobHeadTextureUtil.resolveVecForEntity(player), targetPos, band.getIdealDistance(),
            strategy.secondaryClientClass.getSignedBias(), strategy.secondaryClientClass.getSessionSeed(),
            collectNearbyMobPositions(strategy, targetPos, entityTarget)
        );

        List<String> lines = formatSortedBandEntries(strategy.oOnQ.getItems(), picked);
        String header = "Band " + NebulaRuntime.computeDistance(band.getMinDistance(), 1)
            + "-" + NebulaRuntime.computeDistance(band.getMaxDistance(), 1)
            + ", centre " + NebulaRuntime.computeDistance(band.getIdealDistance(), 1)
            + ", reach " + NebulaRuntime.computeDistance(reach, 1)
            + ", " + lines.size() + " spots";
        return CollectionsKt.plus(CollectionsKt.listOf(header), lines);
    }

    private static List<String> formatSortedBandEntries(List rawEntries, MeleeBandEvaluator.PositionEntry picked) {
        List<MeleeBandEvaluator.PositionEntry> sorted = CollectionsKt.sortedWith(rawEntries, BAND_SCORE_ASCENDING);
        List<String> lines = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(sorted, 10));
        for (MeleeBandEvaluator.PositionEntry entry : sorted) {
            String posText = NebulaRuntime.resolveTextEntry(entry.getPosition());
            double ring = NebulaRuntime.computeDistance(entry.getDistance(), 1);
            double score = NebulaRuntime.computeDistance(entry.getPrimaryDistance(), 2);
            String jumpSuffix = entry.isEnabled() ? " jump" : "";
            String pickedSuffix = picked != null && entry.getCount() == picked.getCount() ? " <- picked" : "";
            lines.add(posText + " ring " + ring + " score " + score + jumpSuffix + pickedSuffix);
        }
        return lines;
    }

    public static boolean isControlsPathSafe(
        MeleeCombatStrategy strategy,
        WalkPathExecutor.Controls controls,
        Vec3 goalPos,
        boolean allowDeepDrop
    ) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return false;
        }
        PlayerPhysicsSimulator startPose = SlayerFootworkController.COMPANION.getPosition();
        PlayerPhysicsSimulator sim = startPose.getPositionPrimary();
        double maxDrop = allowDeepDrop ? 3.0 : 1.5;
        boolean avoidHazards = !JumpTrajectorySimulator.INSTANCE.isWorldLevel(level, startPose.getBoundingBox());

        for (int step = 0; step < 6; step++) {
            controls.applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
            if (sim.isPrimaryEnabled()
                || startPose.getDistanceAlternate() - sim.getDistanceAlternate() > maxDrop
                || (!startPose.isStatePrimary() && sim.isStatePrimary())
                || !(Boolean) strategy.secondaryTransformCallback.invoke(sim.getPosition())
                || (avoidHazards && JumpTrajectorySimulator.INSTANCE.isWorldLevel(level, sim.getBoundingBox()))) {
                return false;
            }
            if (WorldUtils.horizontalDistance(sim.getPosition(), goalPos) <= 1.2) {
                return true;
            }
        }
        return true;
    }

    public static List<Vec3> collectNearbyMobPositions(MeleeCombatStrategy strategy, Vec3 center, CombatTarget combatTarget) {
        double radius = 6.0;
        AABB bounds = new AABB(
            center.x - radius - 1.0,
            center.y - radius - 1.0,
            center.z - radius - 1.0,
            center.x + radius + 1.0,
            center.y + radius + 1.0,
            center.z + radius + 1.0
        );
        Sequence raw = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence filtered = SequencesKt.filter(
            SequencesKt.filter(SequencesKt.filter(raw, LivingEntityFilter.INSTANCE), new DistancePredicate(center, radius)),
            entity -> MeleeCombatStrategy.isMeleeStrategy(strategy, combatTarget, (LivingEntity) entity)
        );
        return SequencesKt.toList(
            SequencesKt.map(filtered, entity -> MeleeCombatStrategy.resolvePositionSecondary((LivingEntity) entity))
        );
    }

    public static boolean isPointInRestrictedRegion(List regions, Vec3 candidate, Vec3 playerPos) {
        if (regions instanceof Collection && ((Collection) regions).isEmpty()) {
            return false;
        }
        for (Object item : regions) {
            SpatialRegion region = (SpatialRegion) item;
            if (regionTouchesFootprint(region, candidate) && (playerPos == null || !regionTouchesFootprint(region, playerPos))) {
                return true;
            }
        }
        return false;
    }

    public static boolean regionTouchesFootprint(SpatialRegion region, Vec3 pos) {
        BlockPos blockPos = BlockPos.containing(pos.x, pos.y, pos.z);
        if (region.containsBlock(blockPos) || region.containsBlock(blockPos.below()) || region.containsPoint(pos)) {
            return true;
        }
        double halfWidth = 0.3;
        BlockPos[] corners = new BlockPos[] {
            BlockPos.containing(pos.x - halfWidth, pos.y, pos.z - halfWidth),
            BlockPos.containing(pos.x + halfWidth, pos.y, pos.z - halfWidth),
            BlockPos.containing(pos.x - halfWidth, pos.y, pos.z + halfWidth),
            BlockPos.containing(pos.x + halfWidth, pos.y, pos.z + halfWidth)
        };
        for (BlockPos corner : corners) {
            if (region.containsBlock(corner) || region.containsBlock(corner.below())) {
                return true;
            }
        }
        return false;
    }

    public static WalkPathExecutor.Controls computeNextTargetControls(
        MeleeCombatStrategy strategy,
        LivingEntity currentTarget,
        CombatTarget combatTarget,
        double reach,
        Function0 nextTargetSupplier
    ) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        LivingEntity nextEntity = resolveNextLivingTarget(strategy, currentTarget, combatTarget, nextTargetSupplier);
        if (nextEntity == null) {
            return null;
        }

        Vec3 nextPos = nextEntity.position();
        Pair pair = SlayerFootworkController.COMPANION.resolvePair(
            player.getYRot(),
            nextPos.x - player.getX(),
            nextPos.z - player.getZ(),
            new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null)
        );
        int forward = ((Number) pair.component1()).intValue();
        int strafe = ((Number) pair.component2()).intValue();
        WalkPathExecutor.Controls controls = new WalkPathExecutor.Controls(forward, strafe, forward > 0);
        if (!isControlsPathSafe(strategy, controls, nextPos, nextEntity.getY() < player.getY() - 1.0)) {
            return null;
        }

        PlayerPhysicsSimulator sim = SlayerFootworkController.COMPANION.getPosition();
        for (int i = 0; i < 3; i++) {
            controls.applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
        }
        double marginReachSq = (reach - 0.3) * (reach - 0.3);
        boolean stillInReach = currentTarget.getBoundingBox().distanceToSqr(sim.getPosition().add(0.0, sim.getFactor(), 0.0)) <= marginReachSq;
        return stillInReach ? controls : new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
    }

    private static LivingEntity resolveNextLivingTarget(
        MeleeCombatStrategy strategy,
        LivingEntity currentTarget,
        CombatTarget combatTarget,
        Function0 nextTargetSupplier
    ) {
        if (nextTargetSupplier == null) {
            return findNearestChainTarget(strategy, currentTarget, combatTarget);
        }
        LivingEntity supplied = (LivingEntity) nextTargetSupplier.invoke();
        return supplied != null && supplied != currentTarget && supplied.isAlive() ? supplied : null;
    }

    public static LivingEntity findNearestChainTarget(
        MeleeCombatStrategy strategy,
        LivingEntity currentTarget,
        CombatTarget combatTarget
    ) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 playerPos = player.position();
        double searchRadius = 16.0;
        AABB bounds = new AABB(
            playerPos.x - searchRadius - 1.0,
            playerPos.y - searchRadius - 1.0,
            playerPos.z - searchRadius - 1.0,
            playerPos.x + searchRadius + 1.0,
            playerPos.y + searchRadius + 1.0,
            playerPos.z + searchRadius + 1.0
        );
        Sequence candidates = SequencesKt.filter(
            SequencesKt.filter(
                SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(bounds), LivingEntityFilter.INSTANCE),
                new DistancePredicate(playerPos, searchRadius)
            ),
            entity -> MeleeCombatStrategy.isTargetEntity(currentTarget, combatTarget, player, (LivingEntity) entity)
        );

        Iterator iterator = candidates.iterator();
        LivingEntity best = null;
        double bestCost = Double.POSITIVE_INFINITY;
        while (iterator.hasNext()) {
            LivingEntity candidate = (LivingEntity) iterator.next();
            double cost = scoreChainCandidate(candidate, playerPos);
            if (best == null || Double.compare(bestCost, cost) > 0) {
                best = candidate;
                bestCost = cost;
            }
        }
        return best;
    }

    private static double scoreChainCandidate(LivingEntity candidate, Vec3 playerPos) {
        Rotation toCandidate = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION,
            candidate.getEyePosition(),
            null,
            2,
            null
        );
        float yawDiff = Math.abs(Rotation.COMPANION.getRotationSecondary().resolveRotationSecondary(toCandidate).getYaw());
        return WorldUtils.horizontalDistance(candidate.position(), playerPos) + (double) yawDiff / 6.0;
    }

    public static Vec3 findBestOrbitStandPosition(
        MeleeCombatStrategy strategy,
        LivingEntity target,
        double desiredDist,
        double reach,
        CombatTarget combatTarget
    ) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }

        StandPositionContext context = new StandPositionContext(strategy, target, reach, combatTarget);
        Vec3 basePos = context.getPosition();
        Vec3 directStand = context.resolvePosition(basePos);
        Vec3 validDirect = directStand != null && context.isPosition(directStand) && context.isPositionPrimary(directStand)
            ? directStand
            : null;

        boolean highAboveBase = target.position().y - basePos.y > desiredDist;
        if (highAboveBase && (validDirect != null || !context.isPrimaryEnabled())) {
            return validDirect;
        }

        Vec3 playerFeet = MobHeadTextureUtil.resolveVecForEntity(player);
        Sequence ringSequence = buildOrbitStandSequence(target, desiredDist, basePos, context);
        Iterator iterator = ringSequence.iterator();
        Vec3 bestSpot = null;
        double bestCost = Double.POSITIVE_INFINITY;

        while (iterator.hasNext()) {
            Vec3 spot = (Vec3) iterator.next();
            double cost = scoreOrbitStandSpot(spot, target, playerFeet);
            if (bestSpot == null || Double.compare(bestCost, cost) > 0) {
                bestSpot = spot;
                bestCost = cost;
            }
        }
        return bestSpot != null ? bestSpot : validDirect;
    }

    private static Sequence buildOrbitStandSequence(
        LivingEntity target,
        double desiredDist,
        Vec3 basePos,
        StandPositionContext context
    ) {
        int sectorCount = 44;
        double stepAngle = (Math.PI * 2.0) / (double) sectorCount;
        double phaseOffset = (double) Math.abs(target.getId() % sectorCount) / (double) sectorCount * stepAngle;
        double radius = RangesKt.coerceAtLeast(desiredDist, 0.7);

        Sequence rawRing = SequencesKt.map(
            CollectionsKt.asSequence(RangesKt.until(0, sectorCount)),
            idxObj -> MeleeCombatStrategy.createPosition(
                stepAngle,
                phaseOffset,
                target,
                radius,
                basePos,
                KotlinReflectBridge.unboxInt(idxObj)
            )
        );
        Sequence resolved = SequencesKt.mapNotNull(rawRing, vec -> context.resolvePosition((Vec3) vec));
        Sequence validPos = SequencesKt.filter(resolved, vec -> context.isPosition((Vec3) vec));
        Sequence minSeparation = SequencesKt.filter(validPos, vec -> MeleeCombatStrategy.isTargetEntity(target, (Vec3) vec));
        return SequencesKt.filter(minSeparation, vec -> context.isPositionPrimary((Vec3) vec));
    }

    private static double scoreOrbitStandSpot(Vec3 spot, LivingEntity target, Vec3 playerFeet) {
        double distToTarget = spot.distanceTo(target.position());
        double distToPlayer = spot.distanceTo(playerFeet);
        double verticalPenalty = Math.abs(spot.y - playerFeet.y) * 3.0;
        double crowdingPenalty = RangesKt.coerceAtLeast(1.0 - WorldUtils.horizontalDistance(spot, target.position()), 0.0) * 6.0;
        return distToPlayer * 0.6 + distToTarget * 1.5 + verticalPenalty + crowdingPenalty;
    }

    public static MeleeBandEvaluator.PositionEntry selectBestBandSpot(
        MeleeCombatStrategy strategy,
        LivingEntity target,
        CombatTarget combatTarget,
        MobMotionTracker tracker,
        double reach,
        boolean tanky,
        boolean fleeing,
        double eyeOffset
    ) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        MeleeMovementPlanner.DistanceBand band = strategy.resolveDistanceBand(target, reach, tanky, fleeing, eyeOffset);
        Vec3 predictedHorizontal = computePredictedTargetAnchor(strategy, target, tracker, player, band, fleeing);

        List predictedSpots = predictedHorizontal != null
            ? generateRingCandidates(strategy, target, combatTarget, predictedHorizontal, band, reach, eyeOffset)
            : CollectionsKt.emptyList();

        Vec3 effectiveAnchor = predictedHorizontal != null && !predictedSpots.isEmpty()
            ? predictedHorizontal
            : target.position();
        List effectiveSpots = !predictedSpots.isEmpty()
            ? predictedSpots
            : generateRingCandidates(strategy, target, combatTarget, effectiveAnchor, band, reach, eyeOffset);

        return strategy.oOnQ.resolveItems(
            effectiveSpots,
            strategy.fallbackNestedState,
            MobHeadTextureUtil.resolveVecForEntity(player),
            effectiveAnchor,
            band.getIdealDistance(),
            strategy.secondaryClientClass.getSignedBias(),
            strategy.secondaryClientClass.getSessionSeed(),
            collectNearbyMobPositions(strategy, effectiveAnchor, combatTarget)
        );
    }

    private static Vec3 computePredictedTargetAnchor(
        MeleeCombatStrategy strategy,
        LivingEntity target,
        MobMotionTracker tracker,
        LocalPlayer player,
        MeleeMovementPlanner.DistanceBand band,
        boolean fleeing
    ) {
        if (tracker.getBehaviorState() == MobMotionTracker.MotionState.TELEPORTED
            || !(Boolean) strategy.nestedState.getUsePredictedLookVec().invoke()) {
            return null;
        }
        Vec3 rawPredicted;
        if (fleeing) {
            Double interceptTicks = tracker.estimateInterceptTicks(
                player.position(),
                MovementInputTracker.INSTANCE.getDistance(),
                band.getIdealDistance()
            );
            rawPredicted = tracker.predictLinearPosition(interceptTicks != null ? interceptTicks : 20.0);
        } else {
            rawPredicted = tracker.predictPosition(6.0);
        }
        return rawPredicted != null ? new Vec3(rawPredicted.x, target.getY(), rawPredicted.z) : null;
    }

    public static List<MeleeBandEvaluator.PrimaryPositionEntry> generateRingCandidates(
        MeleeCombatStrategy strategy, LivingEntity target, CombatTarget combatTarget,
        Vec3 anchor, MeleeMovementPlanner.DistanceBand band, double reach, double eyeOffset
    ) {
        StandPositionContext context = new StandPositionContext(strategy, target, reach, combatTarget);
        Vec3 anchorShift = new Vec3(anchor.x - target.getX(), 0.0, anchor.z - target.getZ());
        boolean largeAnchorShift = anchorShift.length() > 2.0;
        Vec3 shiftedBase = context.getPosition().add(anchorShift);

        MeleeBandEvaluator.PrimaryPositionEntry centerCandidate = tryCreateCenterCandidate(
            strategy, target, combatTarget, context, shiftedBase, anchorShift, largeAnchorShift, reach, eyeOffset
        );

        double radiusPadding = Math.max(0.0, (double) target.getBbWidth() / 2.0 - 0.3);
        Pair[] rings = new Pair[] {
            TuplesKt.to(band.getIdealDistance() - 0.5, 16),
            TuplesKt.to(band.getIdealDistance(), 24),
            TuplesKt.to(Math.min(band.getIdealDistance() + 0.6, reach - 0.3), 24)
        };

        List<MeleeBandEvaluator.PrimaryPositionEntry> builder = CollectionsKt.createListBuilder();
        for (int ringIndex = 0; ringIndex < rings.length; ringIndex++) {
            double rawRadius = ((Number) rings[ringIndex].component1()).doubleValue();
            int sectorCount = ((Number) rings[ringIndex].component2()).intValue();
            double radius = RangesKt.coerceAtLeast(rawRadius, 0.7) + radiusPadding;
            addSectorCandidatesForRing(
                strategy, target, combatTarget, context, anchor, shiftedBase.y,
                anchorShift, largeAnchorShift, reach, eyeOffset, ringIndex, sectorCount, radius, builder
            );
        }
        return CollectionsKt.plus(CollectionsKt.build(builder), CollectionsKt.listOfNotNull(centerCandidate));
    }

    private static MeleeBandEvaluator.PrimaryPositionEntry tryCreateCenterCandidate(
        MeleeCombatStrategy strategy,
        LivingEntity target,
        CombatTarget combatTarget,
        StandPositionContext context,
        Vec3 shiftedBase,
        Vec3 anchorShift,
        boolean largeAnchorShift,
        double reach,
        double eyeOffset
    ) {
        Vec3 standPos = context.resolvePosition(shiftedBase);
        if (standPos == null || !context.isPosition(standPos)) {
            return null;
        }
        Boolean needsJump = evaluateCandidateJumpRequirement(
            largeAnchorShift,
            anchorShift,
            strategy,
            combatTarget,
            reach,
            eyeOffset,
            context,
            target,
            standPos
        );
        return needsJump != null ? new MeleeBandEvaluator.PrimaryPositionEntry(-1, standPos, 0.0, needsJump) : null;
    }

    private static void addSectorCandidatesForRing(
        MeleeCombatStrategy strategy,
        LivingEntity target,
        CombatTarget combatTarget,
        StandPositionContext context,
        Vec3 anchor,
        double probeY,
        Vec3 anchorShift,
        boolean largeAnchorShift,
        double reach,
        double eyeOffset,
        int ringIndex,
        int sectorCount,
        double radius,
        List<MeleeBandEvaluator.PrimaryPositionEntry> out
    ) {
        double stepAngle = (Math.PI * 2.0) / (double) sectorCount;
        double phaseOffset = (double) Math.abs(target.getId() % sectorCount) / (double) sectorCount * stepAngle;

        for (int sector = 0; sector < sectorCount; sector++) {
            double angle = stepAngle * (double) sector + phaseOffset;
            Vec3 probe = new Vec3(anchor.x + radius * Math.cos(angle), probeY, anchor.z + radius * Math.sin(angle));
            Vec3 standPos = context.resolvePosition(probe);
            if (standPos == null) {
                standPos = strategy.resolveDropStandPosition(probe);
                if (standPos == null) {
                    continue;
                }
            }
            if (!context.isPosition(standPos)
                || strategy.oOnQ.hasPosition(standPos)
                || WorldUtils.horizontalDistance(standPos, anchor) < 0.75) {
                continue;
            }
            Boolean needsJump = evaluateCandidateJumpRequirement(
                largeAnchorShift,
                anchorShift,
                strategy,
                combatTarget,
                reach,
                eyeOffset,
                context,
                target,
                standPos
            );
            if (needsJump != null) {
                out.add(new MeleeBandEvaluator.PrimaryPositionEntry(ringIndex * 100 + sector, standPos, radius, needsJump));
            }
        }
    }

    public static Boolean evaluateCandidateJumpRequirement(
        boolean largeAnchorShift,
        Vec3 anchorShift,
        MeleeCombatStrategy strategy,
        CombatTarget combatTarget,
        double reach,
        double eyeOffset,
        StandPositionContext context,
        LivingEntity target,
        Vec3 standPos
    ) {
        if (largeAnchorShift) {
            return false;
        }
        Vec3 unshiftedPos = standPos.subtract(anchorShift);
        double standingEyeHeight = (double) MinecraftAccessor.getPlayer().getEyeHeight() + eyeOffset;
        if (strategy.canHitFromHeight(combatTarget, unshiftedPos, reach, standingEyeHeight)) {
            return false;
        }
        boolean allowJumpHit = context.isPrimaryEnabled() || target.getY() - standPos.y > 1.0;
        return allowJumpHit && strategy.canHitAtJumpPeak(combatTarget, unshiftedPos, reach) ? true : null;
    }

    public static MeleeMovementPlanner.DistanceBand computeDistanceBand(
        MeleeCombatStrategy strategy, LivingEntity target, double reach,
        boolean tanky, boolean fleeing, boolean backUp, double eyeY
    ) {
        AABB box = target.getBoundingBox();
        double verticalGap = Math.max(Math.max(box.minY - eyeY, eyeY - box.maxY), 0.0);
        double maxHorizReach = Math.sqrt(Math.max((reach - 0.3) * (reach - 0.3) - verticalGap * verticalGap, 0.0)) + 0.3;
        double[] rawBounds = selectRawBandBounds(strategy, reach, maxHorizReach, tanky, fleeing);

        double clampedMax = RangesKt.coerceAtLeast(Math.min(rawBounds[1], maxHorizReach), 0.5);
        if (!backUp) {
            return new MeleeMovementPlanner.DistanceBand(0.0, clampedMax, RangesKt.coerceIn(rawBounds[2], 0.0, clampedMax), 0.0);
        }
        double clampedMin = RangesKt.coerceAtLeast(Math.min(rawBounds[0], clampedMax - 0.3), 0.0);
        return new MeleeMovementPlanner.DistanceBand(
            clampedMin, clampedMax, RangesKt.coerceIn(rawBounds[2], clampedMin, clampedMax), Math.min(rawBounds[3], clampedMin)
        );
    }

    private static double[] selectRawBandBounds(
        MeleeCombatStrategy strategy, double reach, double maxHorizReach, boolean tanky, boolean fleeing
    ) {
        if (strategy.nestedState.isFarEnd()) {
            return new double[] { maxHorizReach - 0.4, maxHorizReach, maxHorizReach - 0.15, maxHorizReach - 0.8 };
        }
        if (fleeing) {
            return new double[] { 0.8, reach - 0.5, 1.6, 0.6 };
        }
        if (tanky) {
            return new double[] { 1.5, Math.min(reach - 0.3, 2.5), 2.0, 1.1 };
        }
        double optimalRange = strategy.nestedState.getOptimalRange();
        return new double[] { Math.max(1.0, optimalRange - 0.6), Math.min(reach - 0.35, optimalRange + 0.4), optimalRange, 0.8 };
    }

    public record DistancePredicate(Vec3 position, double distance) implements Function1 {

        public Boolean resolveActive(Entity entity) {
            return entity.position().distanceTo(this.position) < this.distance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive((Entity) obj);
        }
    }

    public static final class LivingEntityFilter implements Function1 {

        public static final LivingEntityFilter INSTANCE = new LivingEntityFilter();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class StandPositionContext {

        public final MeleeCombatStrategy strategy;
        public final LivingEntity targetEntity;
        public final double distance;
        public final CombatTarget combatTarget;
        public final LocalPlayer player;
        public final Level worldLevel;
        public final Vec3 position;
        public final boolean enabled;
        public final boolean primaryEnabled;

        public StandPositionContext(
            MeleeCombatStrategy strategy,
            LivingEntity targetEntity,
            double distance,
            CombatTarget combatTarget
        ) {
            this.strategy = strategy;
            this.targetEntity = targetEntity;
            this.distance = distance;
            this.combatTarget = combatTarget;
            this.player = MinecraftAccessor.getPlayer();
            this.worldLevel = targetEntity.level();
            this.position = MeleeCombatStrategy.resolvePositionSecondary(strategy, targetEntity);
            this.enabled = targetEntity.isInWater()
                || WorldUtils.getLoadedBlockState(WorldUtils.toBlockPos(this.position)).getFluidState().is(FluidTags.WATER);
            this.primaryEnabled = MeleeCombatStrategy.isMeleeStrategyAlt(strategy, targetEntity, distance, this.position);
        }

        public final Vec3 getPosition() {
            return this.position;
        }

        public final boolean isPrimaryEnabled() {
            return this.primaryEnabled;
        }

        public final boolean isPosition(Vec3 candidate) {
            if (this.strategy.isPositionBlacklisted(candidate)
                || MeleeCombatStrategy.invokeWithDefaults(this.strategy, candidate, null, 2, null)) {
                return false;
            }
            AABB movedBox = this.player.getBoundingBox().move(candidate.subtract(this.player.position())).inflate(0.03, 0.0, 0.03);
            return this.worldLevel.noCollision(this.player, movedBox)
                && (this.enabled || !this.worldLevel.containsAnyLiquid(movedBox))
                && this.worldLevel.getBlockStatesIfLoaded(movedBox).noneMatch(StandPositionContext::isLavaBlock);
        }

        public final Vec3 resolvePosition(Vec3 probe) {
            Vec3 groundStand = MeleeCombatStrategy.resolvePositionAlt(this.strategy, probe);
            if (groundStand != null || !this.enabled) {
                return groundStand;
            }
            BlockPos baseBlock = WorldUtils.toBlockPos(probe);
            for (int y = baseBlock.getY() + 3; y >= baseBlock.getY() - 4; y--) {
                BlockPos checkPos = BlockPos.containing(probe.x, y, probe.z);
                BlockState state = WorldUtils.getLoadedBlockState(checkPos);
                if (!state.getFluidState().isEmpty() && WorldUtils.getLoadedBlockState(checkPos.above()).getFluidState().isEmpty()) {
                    double surfaceY = (double) checkPos.getY() + (double) state.getFluidState().getHeight(this.worldLevel, checkPos);
                    return new Vec3(probe.x, surfaceY, probe.z);
                }
            }
            return null;
        }

        public final boolean isPositionPrimary(Vec3 candidate) {
            return MeleeCombatStrategy.valueWithDefaults(this.strategy, this.combatTarget, candidate, this.distance, 0.0, 4, null)
                || (this.primaryEnabled && MeleeCombatStrategy.isMeleeStrategy(this.strategy, this.combatTarget, candidate, this.distance));
        }

        public static boolean isLavaBlock(BlockState blockState) {
            return blockState.getFluidState().is(FluidTags.LAVA);
        }
    }
}
