package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.util.pathfinding.aotv.AotvLanding;
import zip.nebula.client.util.pathfinding.aotv.AotvTeleport;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathTimingProfile;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneBlockEntry;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.rotation.core.Rotation;

public final class TeleportChainPlanner {
    private static final float[] AOTV_YAW_OFFSETS = new float[]{0.0F, 18.0F, -18.0F, 38.0F, -38.0F, 65.0F, -65.0F};
    private static final float[] AOTV_PITCH_OFFSETS = new float[]{0.0F, -14.0F, 12.0F, -28.0F, 24.0F, -45.0F};

    public record AotvChainLeg(PathSegment.Aotv segment, Vec3 endFeet, float tickCost) {
    }

    public record EtherwarpChainLeg(PathSegment.Etherwarp segment, Vec3 endFeet, float tickCost) {
    }

    private record AotvSearchSpec(
        Vec3 goalFeet,
        int aotvDist,
        double eyeHeight,
        float aotvBaseTicks,
        float aimTicks,
        float perDegTicks,
        float aotvWeight,
        AotvTuning tuning,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidBlocks,
        Set<SearchModels.BlockPair> refusedPairs,
        HyperlaneWorldState world
    ) {
        static AotvSearchSpec create(
            Vec3 goalFeet,
            SearchModels.HybridPlanRequest req,
            Set<Long> avoidBlocks,
            Set<SearchModels.BlockPair> refusedPairs,
            HyperlaneWorldState world
        ) {
            PathTimingProfile timing = req.timing();
            return new AotvSearchSpec(
                goalFeet,
                req.aotvDistance() > 0 ? req.aotvDistance() : 12,
                req.aotvEyeHeight() > 0.2 ? req.aotvEyeHeight() : 1.62,
                timing != null && timing.getAotv() > 0.1F ? timing.getAotv() : 4.0F,
                timing != null ? Math.max(0.0F, timing.getAim()) : 6.0F,
                timing != null ? Math.max(0.0F, timing.getPerDegree()) : 0.02F,
                req.weights() != null && req.weights().getAotv() > 0.01F ? req.weights().getAotv() : 1.0F,
                AotvTuning.fromWorld(world),
                req,
                avoidBlocks,
                refusedPairs,
                world
            );
        }
    }

    private record AotvTuning(
        float turn90,
        float turnPower,
        float zigzag,
        float zigzagMin,
        float reversal,
        float reversalAngle,
        float room,
        float roomReach,
        float unsteady,
        float firstTurn,
        float pitch,
        float firstPitch,
        float shortHop,
        float shortHopDist
    ) {
        static AotvTuning fromWorld(HyperlaneWorldState w) {
            return new AotvTuning(
                w.getTuningFloat("aotv.turn_90", 4.0F),
                w.getTuningFloat("aotv.turn_power", 1.5F),
                w.getTuningFloat("aotv.zigzag", 1.5F),
                w.getTuningFloat("aotv.zigzag_min", 4.0F),
                w.getTuningFloat("aotv.reversal", 16.0F),
                w.getTuningFloat("aotv.reversal_angle", 120.0F),
                w.getTuningFloat("aotv.room", 1.0F),
                w.getTuningFloat("aotv.room_reach", 6.0F),
                w.getTuningFloat("aotv.unsteady", 3.0F),
                w.getTuningFloat("aotv.first_turn", 1.0F),
                w.getTuningFloat("aotv.pitch", 1.0F),
                w.getTuningFloat("aotv.first_pitch", 0.5F),
                w.getTuningFloat("plan.short_hop", 20.0F),
                w.getTuningFloat("plan.short_hop_dist", 4.0F)
            );
        }
    }

    private static final class AotvNode {
        final long cellKey;
        final Vec3 feet;
        final Rotation lastRot;
        final AotvTeleport teleport;
        final float g;
        final float f;
        final int hops;
        final AotvNode parent;
        boolean closed;

        AotvNode(
            long cellKey,
            Vec3 feet,
            Rotation lastRot,
            AotvTeleport teleport,
            float g,
            float f,
            int hops,
            AotvNode parent
        ) {
            this.cellKey = cellKey;
            this.feet = feet;
            this.lastRot = lastRot;
            this.teleport = teleport;
            this.g = g;
            this.f = f;
            this.hops = hops;
            this.parent = parent;
        }
    }

    private TeleportChainPlanner() {
    }

    public static AotvChainLeg planAotvChain(
        Vec3 startFeet,
        Vec3 goalFeet,
        double goalRadius,
        Rotation initialView,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidBlocks,
        Set<SearchModels.BlockPair> refusedPairs,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        if (!req.hasAotv() || session.checkAbortStatus() != SearchModels.STATUS_FOUND) {
            return null;
        }
        double totalDist = startFeet.distanceTo(goalFeet);
        if (totalDist < 2.2) {
            return null;
        }

        AotvSearchSpec spec = AotvSearchSpec.create(goalFeet, req, avoidBlocks, refusedPairs, world);
        double acceptRadius = Math.max(1.5, goalRadius);
        int maxHops = Math.min(20, Math.max(3, (int) Math.ceil(totalDist / Math.max(3.0, spec.aotvDist() * 0.55)) + 3));
        int maxExp = Math.min(900, Math.max(120, req.maxAnchors() > 0 ? req.maxAnchors() * 3 : 360));

        long startCell = quantizeAotvCell(startFeet);
        float initH = (float) (totalDist / spec.aotvDist()) * spec.aotvBaseTicks();
        AotvNode root = new AotvNode(startCell, startFeet, initialView, null, 0.0F, initH, 0, null);
        return runAotvSearchLoop(root, totalDist, acceptRadius, maxHops, maxExp, spec, session);
    }

    private static AotvChainLeg runAotvSearchLoop(
        AotvNode root,
        double totalDist,
        double acceptRadius,
        int maxHops,
        int maxExp,
        AotvSearchSpec spec,
        SearchProgressTracker.SearchSession session
    ) {
        Map<Long, AotvNode> bestByCell = new HashMap<>(256);
        PriorityQueue<AotvNode> open = new PriorityQueue<>(Comparator.comparingDouble(n -> n.f));
        bestByCell.put(root.cellKey, root);
        open.add(root);

        AotvNode bestNearGoal = null;
        double bestNearDist = Double.MAX_VALUE;
        int exp = 0;

        while (!open.isEmpty() && exp < maxExp) {
            AotvNode cur = open.poll();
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
                return buildAotvLeg(cur, spec.world());
            }
            if (cur.hops > 0 && dGoal < bestNearDist && dGoal < totalDist * 0.65) {
                bestNearDist = dGoal;
                bestNearGoal = cur;
            }
            if (cur.hops < maxHops) {
                expandAotvNeighbors(cur, spec, bestByCell, open);
            }
        }
        return (bestNearGoal != null && spec.req().hasWalk()) ? buildAotvLeg(bestNearGoal, spec.world()) : null;
    }

    private static void expandAotvNeighbors(
        AotvNode cur,
        AotvSearchSpec spec,
        Map<Long, AotvNode> bestByCell,
        PriorityQueue<AotvNode> open
    ) {
        Vec3 curEye = new Vec3(cur.feet.x, cur.feet.y + spec.eyeHeight(), cur.feet.z);
        Vec3 goalAim = new Vec3(spec.goalFeet().x, spec.goalFeet().y + 1.0, spec.goalFeet().z);
        Rotation toGoalRot = SearchModels.rotationBetween(curEye, goalAim);
        BlockPos fromBlock = BlockPos.containing(cur.feet);

        for (float dYaw : AOTV_YAW_OFFSETS) {
            for (float dPitch : AOTV_PITCH_OFFSETS) {
                Rotation candRot = new Rotation(
                    SearchModels.wrapDegrees(toGoalRot.getYaw() + dYaw),
                    SearchModels.clampPitch(toGoalRot.getPitch() + dPitch)
                );
                if (spec.req().gcdGrid() != null && spec.req().gcdGrid().isEnabled()) {
                    candRot = spec.req().gcdGrid().snap(candRot);
                }
                tryRelaxAotvCandidate(cur, fromBlock, candRot, spec, bestByCell, open);
            }
        }
    }

    private static void tryRelaxAotvCandidate(
        AotvNode cur,
        BlockPos fromBlock,
        Rotation candRot,
        AotvSearchSpec spec,
        Map<Long, AotvNode> bestByCell,
        PriorityQueue<AotvNode> open
    ) {
        AotvLanding landing = spec.world().raycastTeleport(cur.feet, spec.eyeHeight(), candRot, spec.aotvDist());
        if (landing == null || landing.getFeet() == null) {
            return;
        }
        Vec3 nextFeet = landing.getFeet();
        double hopDist = cur.feet.distanceTo(nextFeet);
        if (hopDist < 1.75 || !isAotvDestinationAllowed(fromBlock, nextFeet, spec)) {
            return;
        }

        float hopCost = priceAotvHop(cur, candRot, landing, hopDist, spec);
        float nextG = cur.g + hopCost;
        long cellKey = quantizeAotvCell(nextFeet);
        AotvNode existing = bestByCell.get(cellKey);
        if (existing != null && (existing.closed || existing.g <= nextG + 0.05F)) {
            return;
        }

        float h = (float) (nextFeet.distanceTo(spec.goalFeet()) / Math.max(4.0, spec.aotvDist()))
            * spec.aotvBaseTicks()
            * spec.aotvWeight();
        AotvTeleport tp = new AotvTeleport(candRot, nextFeet);
        AotvNode nextNode = new AotvNode(cellKey, nextFeet, candRot, tp, nextG, nextG + h, cur.hops + 1, cur);
        bestByCell.put(cellKey, nextNode);
        open.add(nextNode);
    }

    private static boolean isAotvDestinationAllowed(BlockPos fromBlock, Vec3 nextFeet, AotvSearchSpec spec) {
        BlockPos toBlock = BlockPos.containing(nextFeet);
        if (spec.avoidBlocks() != null && spec.avoidBlocks().contains(toBlock.asLong())) {
            return false;
        }
        if (spec.refusedPairs() != null
            && !spec.refusedPairs().isEmpty()
            && spec.refusedPairs().contains(new SearchModels.BlockPair(fromBlock, toBlock))) {
            return false;
        }
        if (SearchModels.isInsideAnyBox(spec.req().noTeleport(), nextFeet, 0.3)
            || SearchModels.isExcludedPoint(spec.req().blacklisted(), nextFeet)) {
            return false;
        }
        HyperlaneBlockEntry below = spec.world().getBlockEntryAt(toBlock.below());
        return !below.isLava() && !below.isDamageHazard();
    }

    private static AotvChainLeg buildAotvLeg(AotvNode endNode, HyperlaneWorldState world) {
        List<AotvTeleport> chain = new ArrayList<>(endNode.hops);
        for (AotvNode n = endNode; n != null && n.teleport != null; n = n.parent) {
            chain.add(n.teleport);
        }
        Collections.reverse(chain);
        if (chain.isEmpty()) {
            return null;
        }
        Vec3 finalFeet = endNode.feet;
        SurfaceInfo snapped = WalkGraphSearch.snapSurface(finalFeet, world);
        if (snapped != null && Math.abs(snapped.getFeet().y - finalFeet.y) <= 1.5) {
            finalFeet = snapped.getFeet();
        }
        return new AotvChainLeg(new PathSegment.Aotv(chain), finalFeet, Math.max(1.0F, endNode.g));
    }

    private static float priceAotvHop(
        AotvNode prev,
        Rotation rot,
        AotvLanding landing,
        double hopDist,
        AotvSearchSpec spec
    ) {
        AotvTuning t = spec.tuning();
        float ticks = spec.aotvBaseTicks() + computeAotvTurnTicks(prev, rot, spec, t);
        if (!landing.isFull()) {
            ticks += t.unsteady();
        }
        if (hopDist < t.shortHopDist()) {
            float frac = (float) ((t.shortHopDist() - hopDist) / Math.max(1.0F, t.shortHopDist()));
            ticks += t.shortHop() * frac;
        }
        double room = spec.world().minObstacleClearance(landing.getFeet(), Math.min(3.5, t.roomReach()));
        if (room < 0.8) {
            ticks += t.room() * (float) (0.8 - room);
        }
        return Math.max(1.0F, ticks * spec.aotvWeight());
    }

    private static float computeAotvTurnTicks(
        AotvNode prev,
        Rotation rot,
        AotvSearchSpec spec,
        AotvTuning t
    ) {
        if (prev.hops == 0) {
            float firstTicks = spec.aimTicks() * 0.5F + Math.abs(rot.getPitch()) * 0.015F * t.firstPitch();
            if (prev.lastRot != null) {
                float firstTurn = SearchModels.angularDistanceDegrees(prev.lastRot, rot);
                firstTicks += firstTurn * spec.perDegTicks() * t.firstTurn();
            }
            return firstTicks;
        }
        if (prev.lastRot == null) {
            return 0.0F;
        }
        float turnDeg = SearchModels.angularDistanceDegrees(prev.lastRot, rot);
        float ticks = turnDeg * spec.perDegTicks() + t.turn90() * (float) Math.pow(turnDeg / 90.0F, t.turnPower());
        if (turnDeg >= t.reversalAngle()) {
            ticks += t.reversal();
        } else if (prev.parent != null && prev.parent.lastRot != null) {
            float prevYawDelta = SearchModels.wrapDegrees(prev.lastRot.getYaw() - prev.parent.lastRot.getYaw());
            float curYawDelta = SearchModels.wrapDegrees(rot.getYaw() - prev.lastRot.getYaw());
            if (Math.abs(prevYawDelta) >= t.zigzagMin()
                && Math.abs(curYawDelta) >= t.zigzagMin()
                && prevYawDelta * curYawDelta < 0.0F) {
                ticks += t.zigzag();
            }
        }
        return ticks + Math.abs(rot.getPitch() - prev.lastRot.getPitch()) * 0.015F * t.pitch();
    }

    private static long quantizeAotvCell(Vec3 p) {
        int x = Math.floorDiv((int) Math.floor(p.x), 2);
        int y = Math.floorDiv((int) Math.floor(p.y), 2);
        int z = Math.floorDiv((int) Math.floor(p.z), 2);
        return BlockPos.asLong(x, y, z);
    }

    public static EtherwarpChainLeg planEtherwarpChain(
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
        return EtherwarpChainPlanner.planEtherwarpChain(
            startFeet,
            goalFeet,
            goalRadius,
            explicitStage,
            initialView,
            req,
            avoidBlocks,
            refusedPairs,
            session,
            world
        );
    }

    public static EtherwarpTeleport findValidEtherwarpAim(
        Vec3 eye,
        Vec3 standFeet,
        BlockPos targetBlock,
        double range,
        Rotation refRot,
        SearchModels.MouseGridSpec gcdGrid,
        HyperlaneWorldState world
    ) {
        return EtherwarpChainPlanner.findValidEtherwarpAim(
            eye,
            standFeet,
            targetBlock,
            range,
            refRot,
            gcdGrid,
            world
        );
    }
}
