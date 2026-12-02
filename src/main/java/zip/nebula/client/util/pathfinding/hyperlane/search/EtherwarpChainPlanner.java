package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathTimingProfile;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpStop;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.hyperlane.search.TeleportChainPlanner.EtherwarpChainLeg;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.rotation.core.Rotation;

final class EtherwarpChainPlanner {
    private static final double[][] EW_AIM_SAMPLES = new double[][]{
        {0.5, 0.96, 0.5},
        {0.5, 0.5, 0.5},
        {0.3, 0.85, 0.3},
        {0.7, 0.85, 0.7},
        {0.3, 0.85, 0.7},
        {0.7, 0.85, 0.3},
        {0.5, 0.2, 0.5}
    };

    private static final int[][] GCD_STEP_OFFSETS = new int[][]{
        {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, 1}, {1, -1}, {-1, -1}
    };

    private record ScoredBlock(BlockPos pos, double remGoalDist) {
    }

    private record EwSearchSpec(
        Vec3 goalFeet,
        double range,
        double eyeHeight,
        int maxSuccessors,
        float ewBaseTicks,
        float ewAimTicks,
        float ewPerDeg,
        float ewWeight,
        float ewTurnWeight,
        float shortWarpPenalty,
        float shortWarpDist,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidBlocks,
        Set<SearchModels.BlockPair> refusedPairs,
        HyperlaneWorldState world
    ) {
        static EwSearchSpec create(
            Vec3 goalFeet,
            SearchModels.HybridPlanRequest req,
            Set<Long> avoidBlocks,
            Set<SearchModels.BlockPair> refusedPairs,
            HyperlaneWorldState world
        ) {
            PathTimingProfile timing = req.timing();
            float baseTicks = timing != null && timing.getEtherwarp() > 0.1F ? timing.getEtherwarp() : 10.0F;
            if (req.zpew()) {
                baseTicks *= 0.45F;
            }
            return new EwSearchSpec(
                goalFeet,
                req.etherwarpRange() > 2.0 ? req.etherwarpRange() : 57.0,
                req.etherwarpEyeHeight() > 0.2 ? req.etherwarpEyeHeight() : 1.54,
                req.etherwarpSuccessors() > 0 ? req.etherwarpSuccessors() : 24,
                baseTicks,
                timing != null ? Math.max(0.0F, timing.getEwAim()) : 6.0F,
                timing != null ? Math.max(0.0F, timing.getEwPerDegree()) : 0.02F,
                req.weights() != null && req.weights().getEtherwarp() > 0.01F ? req.weights().getEtherwarp() : 1.0F,
                world.getTuningFloat("ew.turn", 2.0F),
                world.getTuningFloat("plan.short_warp", 16.0F),
                world.getTuningFloat("plan.short_warp_dist", 12.0F),
                req,
                avoidBlocks,
                refusedPairs,
                world
            );
        }
    }

    private static final class EwNode {
        final long blockKey;
        final Vec3 feet;
        final Rotation lastRot;
        final EtherwarpTeleport teleport;
        final float g;
        final float f;
        final int hops;
        final EwNode parent;
        boolean closed;

        EwNode(
            long blockKey,
            Vec3 feet,
            Rotation lastRot,
            EtherwarpTeleport teleport,
            float g,
            float f,
            int hops,
            EwNode parent
        ) {
            this.blockKey = blockKey;
            this.feet = feet;
            this.lastRot = lastRot;
            this.teleport = teleport;
            this.g = g;
            this.f = f;
            this.hops = hops;
            this.parent = parent;
        }
    }

    private EtherwarpChainPlanner() {
    }

    static EtherwarpChainLeg planEtherwarpChain(
        Vec3 startFeet,
        Vec3 goalFeet,
        double goalRadius,
        EtherwarpTarget explicitStage,
        Rotation initialView,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidBlocks,
        Set<SearchModels.BlockPair> refusedPairs,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        if (!req.hasEtherwarp() || session.checkAbortStatus() != SearchModels.STATUS_FOUND) {
            return null;
        }
        EwSearchSpec spec = EwSearchSpec.create(goalFeet, req, avoidBlocks, refusedPairs, world);
        if (explicitStage != null) {
            return planSingleStageWarp(startFeet, explicitStage, initialView, spec, session);
        }

        double directDist = startFeet.distanceTo(goalFeet);
        if (directDist < 3.5) {
            return null;
        }

        double acceptRadius = Math.max(1.75, goalRadius);
        int maxHops = Math.min(8, Math.max(2, (int) Math.ceil(directDist / Math.max(12.0, spec.range() * 0.65)) + 2));
        int maxExp = Math.min(240, Math.max(48, req.maxAnchors() > 0 ? req.maxAnchors() : 96));

        BlockPos startBlock = BlockPos.containing(startFeet.x, startFeet.y - 0.1, startFeet.z);
        float initH = (float) (directDist / spec.range()) * spec.ewBaseTicks();
        EwNode root = new EwNode(startBlock.asLong(), startFeet, initialView, null, 0.0F, initH, 0, null);
        return runEtherwarpSearchLoop(root, directDist, acceptRadius, maxHops, maxExp, spec, session);
    }

    private static EtherwarpChainLeg runEtherwarpSearchLoop(
        EwNode root,
        double directDist,
        double acceptRadius,
        int maxHops,
        int maxExp,
        EwSearchSpec spec,
        SearchProgressTracker.SearchSession session
    ) {
        Map<Long, EwNode> bestByBlock = new HashMap<>(128);
        PriorityQueue<EwNode> open = new PriorityQueue<>(Comparator.comparingDouble(n -> n.f));
        bestByBlock.put(root.blockKey, root);
        open.add(root);

        EwNode bestPartial = null;
        double bestPartialGoalDist = directDist * 0.7;
        int exp = 0;

        while (!open.isEmpty() && exp < maxExp) {
            EwNode cur = open.poll();
            if (cur.closed) {
                continue;
            }
            cur.closed = true;
            exp++;

            if (session.stepExpansion() != SearchModels.STATUS_FOUND) {
                return null;
            }
            double dGoal = cur.feet.distanceTo(spec.goalFeet());
            if (cur.hops > 0 && dGoal <= acceptRadius) {
                return buildEwLeg(cur);
            }
            if (cur.hops > 0 && dGoal < bestPartialGoalDist) {
                bestPartialGoalDist = dGoal;
                bestPartial = cur;
            }
            if (cur.hops < maxHops) {
                expandEtherwarpSuccessors(cur, spec, bestByBlock, open);
            }
        }
        SearchModels.HybridPlanRequest req = spec.req();
        if (bestPartial != null && (req.hasWalk() || req.hasAotv() || req.hasFly())) {
            return buildEwLeg(bestPartial);
        }
        return null;
    }

    private static void expandEtherwarpSuccessors(
        EwNode cur,
        EwSearchSpec spec,
        Map<Long, EwNode> bestByBlock,
        PriorityQueue<EwNode> open
    ) {
        Vec3 eye = new Vec3(cur.feet.x, cur.feet.y + spec.eyeHeight(), cur.feet.z);
        List<BlockPos> candidates = gatherEtherwarpCandidates(cur.feet, eye, spec);
        BlockPos curStandBlock = BlockPos.containing(cur.feet);

        for (int i = 0, n = candidates.size(); i < n; i++) {
            BlockPos targetBlock = candidates.get(i);
            if (spec.refusedPairs() != null
                && !spec.refusedPairs().isEmpty()
                && spec.refusedPairs().contains(new SearchModels.BlockPair(curStandBlock, targetBlock))) {
                continue;
            }
            EtherwarpTeleport tp = findValidEtherwarpAim(
                eye,
                cur.feet,
                targetBlock,
                spec.range(),
                cur.lastRot,
                spec.req().gcdGrid(),
                spec.world()
            );
            if (tp != null) {
                relaxEtherwarpCandidate(cur, targetBlock, tp, spec, bestByBlock, open);
            }
        }
    }

    private static void relaxEtherwarpCandidate(
        EwNode cur,
        BlockPos targetBlock,
        EtherwarpTeleport tp,
        EwSearchSpec spec,
        Map<Long, EwNode> bestByBlock,
        PriorityQueue<EwNode> open
    ) {
        Vec3 landFeet = new Vec3(targetBlock.getX() + 0.5, targetBlock.getY() + 1.0, targetBlock.getZ() + 0.5);
        SurfaceInfo surf = spec.world().querySurfaceAtBlock(targetBlock.above());
        if (surf != null && Math.abs(surf.getFeet().y - landFeet.y) <= 0.6) {
            landFeet = surf.getFeet();
        }

        double warpDist = cur.feet.distanceTo(landFeet);
        float turnDeg = cur.lastRot != null ? SearchModels.angularDistanceDegrees(cur.lastRot, tp.getRotation()) : 15.0F;
        float hopTicks = spec.ewBaseTicks()
            + spec.ewAimTicks()
            + turnDeg * spec.ewPerDeg()
            + (turnDeg / 90.0F) * spec.ewTurnWeight();
        if (warpDist < spec.shortWarpDist()) {
            float shortFrac = (float) ((spec.shortWarpDist() - warpDist) / Math.max(1.0F, spec.shortWarpDist()));
            hopTicks += spec.shortWarpPenalty() * shortFrac;
        }
        if (tp.margin < 0.08F) {
            hopTicks += (0.08F - tp.margin) * 25.0F;
        }
        hopTicks *= spec.ewWeight();

        float nextG = cur.g + hopTicks;
        long key = targetBlock.asLong();
        EwNode existing = bestByBlock.get(key);
        if (existing != null && (existing.closed || existing.g <= nextG + 0.05F)) {
            return;
        }

        float h = (float) (landFeet.distanceTo(spec.goalFeet()) / spec.range()) * spec.ewBaseTicks() * spec.ewWeight();
        EwNode nextNode = new EwNode(key, landFeet, tp.getRotation(), tp, nextG, nextG + h, cur.hops + 1, cur);
        bestByBlock.put(key, nextNode);
        open.add(nextNode);
    }

    private static EtherwarpChainLeg planSingleStageWarp(
        Vec3 startFeet,
        EtherwarpTarget stage,
        Rotation initialView,
        EwSearchSpec spec,
        SearchProgressTracker.SearchSession session
    ) {
        Vec3 eye = new Vec3(startFeet.x, startFeet.y + spec.eyeHeight(), startFeet.z);
        List<BlockPos> stageCandidates = collectStageBlocks(stage, eye, spec.range(), spec.avoidBlocks(), spec.world());
        if (stageCandidates.isEmpty()) {
            return null;
        }

        BlockPos fromBlock = BlockPos.containing(startFeet);
        EtherwarpTeleport bestTp = null;
        Vec3 bestLandFeet = null;
        float bestScore = Float.MAX_VALUE;
        float bestTicks = 0.0F;

        for (BlockPos cand : stageCandidates) {
            if (session.stepExpansion() != SearchModels.STATUS_FOUND) {
                return null;
            }
            EtherwarpTeleport tp = evaluateStageCandidate(startFeet, eye, fromBlock, cand, initialView, spec);
            if (tp == null) {
                continue;
            }
            Vec3 landFeet = new Vec3(cand.getX() + 0.5, cand.getY() + 1.0, cand.getZ() + 0.5);
            float ticks = computeStageWarpTicks(initialView, tp.getRotation(), spec);
            float score = ticks + computeStageBias(stage, cand, landFeet);
            if (score < bestScore) {
                bestScore = score;
                bestTicks = ticks;
                bestTp = tp;
                bestLandFeet = landFeet;
            }
        }

        if (bestTp == null) {
            return null;
        }
        return new EtherwarpChainLeg(
            new PathSegment.Etherwarp(Collections.singletonList(bestTp)),
            bestLandFeet,
            Math.max(1.0F, bestTicks)
        );
    }

    private static EtherwarpTeleport evaluateStageCandidate(
        Vec3 startFeet,
        Vec3 eye,
        BlockPos fromBlock,
        BlockPos cand,
        Rotation initialView,
        EwSearchSpec spec
    ) {
        if (spec.refusedPairs() != null && spec.refusedPairs().contains(new SearchModels.BlockPair(fromBlock, cand))) {
            return null;
        }
        Vec3 landFeet = new Vec3(cand.getX() + 0.5, cand.getY() + 1.0, cand.getZ() + 0.5);
        if (SearchModels.isInsideAnyBox(spec.req().noTeleport(), landFeet, 0.3)
            || SearchModels.isExcludedPoint(spec.req().blacklisted(), landFeet)) {
            return null;
        }
        return findValidEtherwarpAim(
            eye, startFeet, cand, spec.range(), initialView, spec.req().gcdGrid(), spec.world()
        );
    }

    private static float computeStageWarpTicks(Rotation initialView, Rotation targetRot, EwSearchSpec spec) {
        float turnDeg = initialView != null ? SearchModels.angularDistanceDegrees(initialView, targetRot) : 12.0F;
        return (spec.ewBaseTicks()
            + spec.ewAimTicks()
            + turnDeg * spec.ewPerDeg()
            + (turnDeg / 90.0F) * spec.ewTurnWeight()) * spec.ewWeight();
    }

    private static float computeStageBias(EtherwarpTarget stage, BlockPos cand, Vec3 landFeet) {
        float stageBias = cand.getY() * stage.preferLow;
        if (stage.center != null && stage.preferCenter != 0.0F) {
            stageBias += (float) landFeet.distanceTo(stage.center) * stage.preferCenter;
        }
        return stageBias;
    }

    private static List<BlockPos> collectStageBlocks(
        EtherwarpTarget stage,
        Vec3 eye,
        double range,
        Set<Long> avoidBlocks,
        HyperlaneWorldState world
    ) {
        List<BlockPos> out = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        double maxSq = (range + 1.5) * (range + 1.5);

        if (stage.getBlocks() != null) {
            for (Object o : stage.getBlocks()) {
                tryAddStageBlock((BlockPos) o, eye, maxSq, avoidBlocks, seen, out, world);
            }
        }
        if (stage.getRegions() != null) {
            for (Object o : stage.getRegions()) {
                collectRegionStageBlocks((AABB) o, eye, maxSq, avoidBlocks, seen, out, world);
            }
        }
        return out;
    }

    private static void collectRegionStageBlocks(
        AABB box,
        Vec3 eye,
        double maxSq,
        Set<Long> avoidBlocks,
        Set<Long> seen,
        List<BlockPos> out,
        HyperlaneWorldState world
    ) {
        int minX = (int) Math.floor(box.minX);
        int maxX = (int) Math.floor(box.maxX);
        int minY = (int) Math.floor(box.minY);
        int maxY = (int) Math.floor(box.maxY);
        int minZ = (int) Math.floor(box.minZ);
        int maxZ = (int) Math.floor(box.maxZ);
        for (int x = minX; x <= maxX && out.size() < 96; x++) {
            for (int z = minZ; z <= maxZ && out.size() < 96; z++) {
                collectColumnStageBlocks(x, z, minY, maxY, eye, maxSq, avoidBlocks, seen, out, world);
            }
        }
    }

    private static void collectColumnStageBlocks(
        int x,
        int z,
        int minY,
        int maxY,
        Vec3 eye,
        double maxSq,
        Set<Long> avoidBlocks,
        Set<Long> seen,
        List<BlockPos> out,
        HyperlaneWorldState world
    ) {
        for (int y = minY; y <= maxY && out.size() < 96; y++) {
            tryAddStageBlock(new BlockPos(x, y, z), eye, maxSq, avoidBlocks, seen, out, world);
        }
    }

    private static void tryAddStageBlock(
        BlockPos bp,
        Vec3 eye,
        double maxSq,
        Set<Long> avoidBlocks,
        Set<Long> seen,
        List<BlockPos> out,
        HyperlaneWorldState world
    ) {
        if (bp == null || !seen.add(bp.asLong())) {
            return;
        }
        if (avoidBlocks != null && avoidBlocks.contains(bp.asLong())) {
            return;
        }
        if (Vec3.atCenterOf(bp).distanceToSqr(eye) <= maxSq && world.isEtherwarpLandingValid(bp)) {
            out.add(bp);
        }
    }

    private static List<BlockPos> gatherEtherwarpCandidates(Vec3 curFeet, Vec3 eye, EwSearchSpec spec) {
        List<ScoredBlock> scored = new ArrayList<>(64);
        Set<Long> seen = new HashSet<>(64);
        double maxSq = spec.range() * spec.range();

        for (Vec3 probe : buildEtherwarpProbeCenters(curFeet, spec.goalFeet(), spec.range())) {
            int cx = (int) Math.floor(probe.x);
            int cy = (int) Math.floor(probe.y);
            int cz = (int) Math.floor(probe.z);
            for (int r = 0; r <= 5; r++) {
                probeEtherwarpRing(cx, cy, cz, r, eye, maxSq, spec, seen, scored);
            }
        }

        scored.sort(Comparator.comparingDouble(ScoredBlock::remGoalDist));
        int limit = Math.min(spec.maxSuccessors(), scored.size());
        List<BlockPos> out = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            out.add(scored.get(i).pos());
        }
        return out;
    }

    private static List<Vec3> buildEtherwarpProbeCenters(Vec3 curFeet, Vec3 goalFeet, double range) {
        double distToGoal = curFeet.distanceTo(goalFeet);
        List<Vec3> centers = new ArrayList<>(3);
        if (distToGoal <= range + 3.0) {
            centers.add(new Vec3(goalFeet.x, goalFeet.y - 1.0, goalFeet.z));
        }
        if (distToGoal > 10.0) {
            Vec3 unit = goalFeet.subtract(curFeet).normalize();
            centers.add(curFeet.add(unit.scale(Math.min(range * 0.88, distToGoal))));
            if (distToGoal > range) {
                centers.add(curFeet.add(unit.scale(range * 0.58)));
            }
        }
        return centers;
    }

    private static void probeEtherwarpRing(
        int cx,
        int cy,
        int cz,
        int radius,
        Vec3 eye,
        double maxSq,
        EwSearchSpec spec,
        Set<Long> seen,
        List<ScoredBlock> scored
    ) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) == radius) {
                    evaluateEtherwarpColumn(cx + dx, cy, cz + dz, eye, maxSq, spec, seen, scored);
                }
            }
        }
    }

    private static void evaluateEtherwarpColumn(
        int bx,
        int cy,
        int bz,
        Vec3 eye,
        double maxSq,
        EwSearchSpec spec,
        Set<Long> seen,
        List<ScoredBlock> scored
    ) {
        for (int dy = -3; dy <= 4; dy++) {
            int by = cy + dy;
            long key = BlockPos.asLong(bx, by, bz);
            if (!seen.add(key) || (spec.avoidBlocks() != null && spec.avoidBlocks().contains(key))) {
                continue;
            }
            double dEyeSq = eye.distanceToSqr(bx + 0.5, by + 0.5, bz + 0.5);
            if (dEyeSq < 9.0 || dEyeSq > maxSq) {
                continue;
            }
            BlockPos bp = new BlockPos(bx, by, bz);
            if (!spec.world().isEtherwarpLandingValid(bp)) {
                continue;
            }
            Vec3 landFeet = new Vec3(bx + 0.5, by + 1.0, bz + 0.5);
            if (SearchModels.isInsideAnyBox(spec.req().noTeleport(), landFeet, 0.3)
                || SearchModels.isExcludedPoint(spec.req().blacklisted(), landFeet)) {
                continue;
            }
            scored.add(new ScoredBlock(bp, landFeet.distanceTo(spec.goalFeet())));
        }
    }

    static EtherwarpTeleport findValidEtherwarpAim(
        Vec3 eye,
        Vec3 standFeet,
        BlockPos targetBlock,
        double range,
        Rotation refRot,
        SearchModels.MouseGridSpec gcdGrid,
        HyperlaneWorldState world
    ) {
        EtherwarpTeleport best = null;
        float bestScore = Float.MAX_VALUE;
        double maxDistSq = (range + 0.75) * (range + 0.75);

        for (double[] sample : EW_AIM_SAMPLES) {
            Vec3 aimPt = new Vec3(
                targetBlock.getX() + sample[0],
                targetBlock.getY() + sample[1],
                targetBlock.getZ() + sample[2]
            );
            if (eye.distanceToSqr(aimPt) > maxDistSq) {
                continue;
            }
            Rotation snapped = resolveAimRotation(eye, aimPt, targetBlock, range, gcdGrid, world);
            if (snapped == null) {
                continue;
            }
            EtherwarpStop stop = world.raycastEtherwarp(eye, snapped, range, 0.04F);
            if (stop == null || !stop.isLandable() || !targetBlock.equals(stop.getTarget())) {
                continue;
            }

            float margin = stop.isSteady() ? estimateEtherwarpMargin(eye, snapped, targetBlock, range, world) : 0.03F;
            float turn = refRot != null ? SearchModels.angularDistanceDegrees(refRot, snapped) : 0.0F;
            float score = turn - margin * 20.0F;
            if (score < bestScore) {
                bestScore = score;
                best = new EtherwarpTeleport(targetBlock.immutable(), snapped, margin, standFeet, eye);
                if (stop.isSteady() && margin >= 0.15F) {
                    break;
                }
            }
        }
        return best;
    }

    private static Rotation resolveAimRotation(
        Vec3 eye,
        Vec3 aimPt,
        BlockPos targetBlock,
        double range,
        SearchModels.MouseGridSpec gcdGrid,
        HyperlaneWorldState world
    ) {
        Rotation rawRot = SearchModels.rotationBetween(eye, aimPt);
        boolean useGcd = gcdGrid != null && gcdGrid.isEnabled();
        Rotation snapped = useGcd ? gcdGrid.snap(rawRot) : rawRot;
        EtherwarpStop stop = world.raycastEtherwarp(eye, snapped, range, 0.04F);
        if (stop != null && stop.isLandable() && targetBlock.equals(stop.getTarget())) {
            return snapped;
        }
        return useGcd ? searchNearbyGcdEtherwarpStep(eye, targetBlock, range, snapped, gcdGrid, world) : null;
    }

    private static Rotation searchNearbyGcdEtherwarpStep(
        Vec3 eye,
        BlockPos targetBlock,
        double range,
        Rotation baseSnap,
        SearchModels.MouseGridSpec gcdGrid,
        HyperlaneWorldState world
    ) {
        for (int[] off : GCD_STEP_OFFSETS) {
            Rotation cand = gcdGrid.stepOffset(baseSnap, off[0], off[1]);
            EtherwarpStop s = world.raycastEtherwarp(eye, cand, range, 0.0F);
            if (s != null && s.isLandable() && targetBlock.equals(s.getTarget())) {
                return cand;
            }
        }
        return null;
    }

    private static float estimateEtherwarpMargin(
        Vec3 eye,
        Rotation rot,
        BlockPos targetBlock,
        double range,
        HyperlaneWorldState world
    ) {
        float[] testMargins = new float[]{0.30F, 0.16F, 0.08F};
        for (float m : testMargins) {
            EtherwarpStop check = world.raycastEtherwarp(eye, rot, range, m);
            if (check != null && check.isSteady() && targetBlock.equals(check.getTarget())) {
                return m;
            }
        }
        return 0.05F;
    }

    private static EtherwarpChainLeg buildEwLeg(EwNode endNode) {
        List<EtherwarpTeleport> list = new ArrayList<>(endNode.hops);
        for (EwNode n = endNode; n != null && n.teleport != null; n = n.parent) {
            list.add(n.teleport);
        }
        Collections.reverse(list);
        if (list.isEmpty()) {
            return null;
        }
        return new EtherwarpChainLeg(new PathSegment.Etherwarp(list), endNode.feet, Math.max(1.0F, endNode.g));
    }
}
