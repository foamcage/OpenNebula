package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.hyperlane.search.HybridLegSolver.CandidatePlan;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.rotation.core.Rotation;

public final class HybridRoutePlanner {
    private static final class StagedRouteCursor {
        final List<PathSegment> allSegments = new ArrayList<>();
        float totalCost;
        float walkTicks;
        float flyTicks;
        float ewTicks;
        float aotvTicks;
        Vec3 curFeet;
        boolean curFlying;
        Rotation curView;

        StagedRouteCursor(Vec3 startFeet, boolean startFlying, Rotation initialView) {
            this.curFeet = startFeet;
            this.curFlying = startFlying;
            this.curView = initialView;
        }
    }

    private HybridRoutePlanner() {
    }

    public static byte[] executeOpcode13(byte[] payload, HyperlaneWorldState world) {
        if (payload == null || world == null) {
            return SearchBinaryCodec.NOT_READY_BYTES;
        }
        SearchModels.HybridPlanRequest req = SearchBinaryCodec.decodeHybridPlanRequest(payload);
        SearchProgressTracker.SearchSession session = SearchProgressTracker.startSession(req.budget(), "hybrid plan");
        try {
            Set<Long> avoidPacked = packBlockSet(req.avoidBlocks());
            Rotation initialView = req.gcdGrid() != null ? req.gcdGrid().origin() : null;
            SearchModels.HybridPlanResult result = computeMultiModalPlan(
                req,
                avoidPacked,
                Collections.emptySet(),
                initialView,
                session,
                world
            );
            SearchModels.PlanCache.put(req.planId(), new SearchModels.StoredHybridPlan(req.planId(), req, result));
            return SearchBinaryCodec.encodeHybridPlanResult(result);
        } finally {
            SearchProgressTracker.finishSession(session);
        }
    }

    public static byte[] executeOpcode14(byte[] payload, HyperlaneWorldState world) {
        if (payload == null || world == null) {
            return SearchBinaryCodec.NOT_READY_BYTES;
        }
        SearchModels.ReplanFullRequest replanReq = SearchBinaryCodec.decodeReplanFullRequest(payload);
        SearchModels.StoredHybridPlan stored = SearchModels.PlanCache.get(replanReq.planId());
        if (stored == null) {
            return SearchBinaryCodec.encodeHybridPlanResult(
                SearchModels.HybridPlanResult.empty(SearchModels.STATUS_EXHAUSTED, 0)
            );
        }

        stored.mergeFailures(replanReq.avoidBlocks(), replanReq.refusedPairs(), replanReq.fresh());
        List<BlockPos> mergedAvoid = stored.snapshotAvoid();
        Set<SearchModels.BlockPair> mergedRefused = stored.snapshotRefused();

        boolean startFlying = replanReq.motionCode() == SearchModels.MOTION_FLYING;
        Vec3 startPos = resolveReplanStartPosition(replanReq, stored, world);
        SearchModels.HybridPlanRequest updatedReq = stored.baseRequest.withStartAndGoal(
            replanReq.budget(),
            startPos,
            startFlying,
            stored.baseRequest.goal(),
            mergedAvoid
        );

        SearchProgressTracker.SearchSession session = SearchProgressTracker.startSession(replanReq.budget(), "replan");
        try {
            SearchModels.HybridPlanResult result = computeMultiModalPlan(
                updatedReq,
                packBlockSet(mergedAvoid),
                mergedRefused,
                replanReq.view(),
                session,
                world
            );
            stored.baseRequest = updatedReq;
            stored.lastResult = result;
            return SearchBinaryCodec.encodeHybridPlanResult(result);
        } finally {
            SearchProgressTracker.finishSession(session);
        }
    }

    private static Vec3 resolveReplanStartPosition(
        SearchModels.ReplanFullRequest replanReq,
        SearchModels.StoredHybridPlan stored,
        HyperlaneWorldState world
    ) {
        Vec3 startPos = replanReq.from();
        if (replanReq.motionCode() == SearchModels.MOTION_FALLING && !stored.baseRequest.hasFly()) {
            SurfaceInfo landed = WalkGraphSearch.snapSurface(startPos, world);
            if (landed != null) {
                return landed.getFeet();
            }
        }
        return startPos;
    }

    public static byte[] executeOpcode15(byte[] payload, HyperlaneWorldState world) {
        if (payload == null || world == null) {
            return SearchBinaryCodec.NOT_READY_BYTES;
        }
        SearchModels.RetargetPosRequest retarget = SearchBinaryCodec.decodeRetargetPosRequest(payload);
        SearchModels.StoredHybridPlan stored = SearchModels.PlanCache.get(retarget.planId());
        if (stored == null) {
            return SearchBinaryCodec.encodeHybridPlanResult(
                SearchModels.HybridPlanResult.empty(SearchModels.STATUS_EXHAUSTED, 0)
            );
        }

        boolean startFlying = retarget.motionCode() == SearchModels.MOTION_FLYING;
        List<BlockPos> mergedAvoid = stored.snapshotAvoid();
        Set<SearchModels.BlockPair> mergedRefused = stored.snapshotRefused();
        SearchModels.HybridPlanRequest updatedReq = stored.baseRequest.withStartAndGoal(
            retarget.budget(),
            retarget.from(),
            startFlying,
            retarget.newGoal(),
            mergedAvoid
        );

        SearchProgressTracker.SearchSession session = SearchProgressTracker.startSession(retarget.budget(), "retarget");
        try {
            Rotation initialView = updatedReq.gcdGrid() != null ? updatedReq.gcdGrid().origin() : null;
            SearchModels.HybridPlanResult result = computeMultiModalPlan(
                updatedReq,
                packBlockSet(mergedAvoid),
                mergedRefused,
                initialView,
                session,
                world
            );
            stored.baseRequest = updatedReq;
            stored.lastResult = result;
            return SearchBinaryCodec.encodeHybridPlanResult(result);
        } finally {
            SearchProgressTracker.finishSession(session);
        }
    }

    public static byte[] executeOpcode16(byte[] payload) {
        if (payload != null && payload.length >= 4) {
            SearchModels.PlanCache.remove(SearchBinaryCodec.readIntLE(payload, 0));
        }
        return new byte[0];
    }

    private static SearchModels.HybridPlanResult computeMultiModalPlan(
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        Set<SearchModels.BlockPair> refusedPairs,
        Rotation initialView,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        int abort = session.checkAbortStatus();
        if (abort != SearchModels.STATUS_FOUND) {
            return SearchModels.HybridPlanResult.empty(abort, session.getExpandedCount());
        }

        if (req.stages() != null && !req.stages().isEmpty()) {
            session.enterStage("staged route");
            CandidatePlan staged = solveStagedRoute(req, avoidPacked, refusedPairs, initialView, session, world);
            if (staged != null && !staged.segments().isEmpty()) {
                return staged.toHybridPlanResult(session.getExpandedCount());
            }
            int statusAfterStages = session.checkAbortStatus();
            if (statusAfterStages != SearchModels.STATUS_FOUND) {
                return SearchModels.HybridPlanResult.empty(statusAfterStages, session.getExpandedCount());
            }
        }

        CandidatePlan best = HybridLegSolver.solvePointToPoint(
            req.start(),
            req.startFlying(),
            req.goal(),
            req.radius(),
            req,
            avoidPacked,
            refusedPairs,
            initialView,
            session,
            world
        );

        int endAbort = session.checkAbortStatus();
        if (best == null || best.segments().isEmpty()) {
            int failCode = endAbort != SearchModels.STATUS_FOUND ? endAbort : SearchModels.STATUS_EXHAUSTED;
            return SearchModels.HybridPlanResult.empty(failCode, session.getExpandedCount());
        }
        return best.toHybridPlanResult(session.getExpandedCount());
    }

    private static CandidatePlan solveStagedRoute(
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        Set<SearchModels.BlockPair> refusedPairs,
        Rotation initialView,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        StagedRouteCursor cursor = new StagedRouteCursor(req.start(), req.startFlying(), initialView);
        float switchPenalty = world.getTuningFloat("plan.switch", 3.0F);

        for (EtherwarpTarget stage : req.stages()) {
            if (!advanceToStage(cursor, stage, switchPenalty, req, avoidPacked, refusedPairs, session, world)) {
                return null;
            }
        }

        if (cursor.curFeet.distanceTo(req.goal()) > Math.max(1.0F, req.radius())) {
            CandidatePlan tail = HybridLegSolver.solvePointToPoint(
                cursor.curFeet,
                cursor.curFlying,
                req.goal(),
                req.radius(),
                req,
                avoidPacked,
                refusedPairs,
                cursor.curView,
                session,
                world
            );
            if (tail == null || tail.segments().isEmpty()) {
                return null;
            }
            boolean hadPrev = !cursor.allSegments.isEmpty();
            mergeCandidateIntoCursor(cursor, tail, hadPrev ? switchPenalty : 0.0F);
        }

        return new CandidatePlan(
            cursor.allSegments,
            cursor.totalCost,
            cursor.walkTicks,
            cursor.flyTicks,
            cursor.ewTicks,
            cursor.aotvTicks
        );
    }

    private static boolean advanceToStage(
        StagedRouteCursor cursor,
        EtherwarpTarget stage,
        float switchPenalty,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        Set<SearchModels.BlockPair> refusedPairs,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        if (session.checkAbortStatus() != SearchModels.STATUS_FOUND) {
            return false;
        }
        TeleportChainPlanner.EtherwarpChainLeg directStage = TeleportChainPlanner.planEtherwarpChain(
            cursor.curFeet,
            req.goal(),
            0.0,
            stage,
            cursor.curView,
            req,
            avoidPacked,
            refusedPairs,
            session,
            world
        );
        if (directStage != null) {
            appendStageWarp(cursor, directStage, !cursor.allSegments.isEmpty() ? switchPenalty : 0.0F);
            return true;
        }
        return approachAndRetryStage(cursor, stage, switchPenalty, req, avoidPacked, refusedPairs, session, world);
    }

    private static boolean approachAndRetryStage(
        StagedRouteCursor cursor,
        EtherwarpTarget stage,
        float switchPenalty,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        Set<SearchModels.BlockPair> refusedPairs,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        Vec3 stageHint = HybridLegSolver.resolveStageHint(stage);
        if (stageHint == null) {
            return false;
        }
        CandidatePlan approach = HybridLegSolver.solvePointToPoint(
            cursor.curFeet,
            cursor.curFlying,
            stageHint,
            Math.max(4.0F, (float) (req.etherwarpRange() * 0.5)),
            req,
            avoidPacked,
            refusedPairs,
            cursor.curView,
            session,
            world
        );
        if (approach == null || approach.segments().isEmpty()) {
            return false;
        }
        mergeCandidateIntoCursor(cursor, approach, switchPenalty);
        cursor.curFeet = HybridLegSolver.extractEndPosition(approach.segments(), cursor.curFeet);
        cursor.curFlying = false;

        TeleportChainPlanner.EtherwarpChainLeg retryStage = TeleportChainPlanner.planEtherwarpChain(
            cursor.curFeet, req.goal(), 0.0, stage, cursor.curView, req, avoidPacked, refusedPairs, session, world
        );
        if (retryStage != null) {
            appendStageWarp(cursor, retryStage, 0.0F);
        }
        return true;
    }

    private static void appendStageWarp(
        StagedRouteCursor cursor,
        TeleportChainPlanner.EtherwarpChainLeg leg,
        float extraSwitchCost
    ) {
        HybridLegSolver.appendSegmentMerged(cursor.allSegments, leg.segment());
        cursor.totalCost += leg.tickCost() + extraSwitchCost;
        cursor.ewTicks += leg.tickCost();
        cursor.curFeet = leg.endFeet();
        cursor.curFlying = false;
        List<?> tps = leg.segment().getTeleports();
        if (!tps.isEmpty()) {
            cursor.curView = ((EtherwarpTeleport) tps.get(tps.size() - 1)).getRotation();
        }
    }

    private static void mergeCandidateIntoCursor(StagedRouteCursor cursor, CandidatePlan plan, float extraCost) {
        for (PathSegment s : plan.segments()) {
            HybridLegSolver.appendSegmentMerged(cursor.allSegments, s);
        }
        cursor.totalCost += plan.totalCost() + extraCost;
        cursor.walkTicks += plan.walkTicks();
        cursor.flyTicks += plan.flyTicks();
        cursor.ewTicks += plan.ewTicks();
        cursor.aotvTicks += plan.aotvTicks();
    }

    private static Set<Long> packBlockSet(List<BlockPos> blocks) {
        if (blocks == null || blocks.isEmpty()) {
            return Collections.emptySet();
        }
        Set<Long> set = new HashSet<>(blocks.size() * 2);
        for (BlockPos p : blocks) {
            if (p != null) {
                set.add(p.asLong());
            }
        }
        return set;
    }
}
