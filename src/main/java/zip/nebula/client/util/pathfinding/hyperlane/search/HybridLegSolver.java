package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.util.pathfinding.aotv.AotvTeleport;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.pathfinding.search.PlanMix;
import zip.nebula.client.util.pathfinding.search.SearchBudget;
import zip.nebula.client.util.rotation.core.Rotation;

final class HybridLegSolver {
    private static final int[][] RUNUP_ANCHOR_OFFSETS = new int[][]{
        {5, 0}, {-5, 0}, {0, 5}, {0, -5}, {4, 4}, {-4, 4}, {4, -4}, {-4, -4}
    };

    record CandidatePlan(
        List<PathSegment> segments,
        float totalCost,
        float walkTicks,
        float flyTicks,
        float ewTicks,
        float aotvTicks
    ) {
        static CandidatePlan fromTeleport(
            List<PathSegment> segments,
            float totalCost,
            float walkTicks,
            float tpTicks,
            boolean isEtherwarp
        ) {
            float ew = isEtherwarp ? tpTicks : 0.0F;
            float aotv = isEtherwarp ? 0.0F : tpTicks;
            return new CandidatePlan(segments, totalCost, walkTicks, 0.0F, ew, aotv);
        }

        PlanMix toPlanMix() {
            float sum = this.walkTicks + this.flyTicks + this.ewTicks + this.aotvTicks;
            if (sum <= 1.0E-4F) {
                return new PlanMix(0.0F, 0.0F, 0.0F, 0.0F);
            }
            return new PlanMix(
                this.walkTicks / sum,
                this.flyTicks / sum,
                this.ewTicks / sum,
                this.aotvTicks / sum
            );
        }

        SearchModels.HybridPlanResult toHybridPlanResult(int expandedCount) {
            return new SearchModels.HybridPlanResult(
                SearchModels.STATUS_FOUND,
                this.totalCost,
                expandedCount,
                this.segments,
                this.toPlanMix()
            );
        }
    }

    private record WalkLeg(PathSegment.Walk segment, float ticks, double distance) {
    }

    private record LegPricing(
        float switchPenalty,
        float endWalkLimit,
        float endWalkPrice,
        float airStartPenalty,
        float walkWeight,
        float flyWeight,
        float warpEndWeight
    ) {
        static LegPricing resolve(SearchModels.HybridPlanRequest req, boolean startFlying, HyperlaneWorldState world) {
            return new LegPricing(
                world.getTuningFloat("plan.switch", 3.0F),
                world.getTuningFloat("plan.end_walk", 24.0F),
                world.getTuningFloat("plan.end_walk_price", 10.0F),
                startFlying && !req.hasFly() ? world.getTuningFloat("plan.air_start", 4.0F) : 0.0F,
                req.weights() != null && req.weights().getWalk() > 0.01F ? req.weights().getWalk() : 1.0F,
                req.weights() != null && req.weights().getFly() > 0.01F ? req.weights().getFly() : 1.0F,
                req.weights() != null && req.weights().getWarpAtEnd() > 0.01F ? req.weights().getWarpAtEnd() : 1.0F
            );
        }
    }

    private HybridLegSolver() {
    }

    static CandidatePlan solvePointToPoint(
        Vec3 start,
        boolean startFlying,
        Vec3 goal,
        float radius,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        Set<SearchModels.BlockPair> refusedPairs,
        Rotation initialView,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        LegPricing pricing = LegPricing.resolve(req, startFlying, world);
        CandidatePlan best = tryWalkCandidate(start, startFlying, goal, radius, pricing, req, avoidPacked, session, world);

        if (req.hasEtherwarp() && session.checkAbortStatus() == SearchModels.STATUS_FOUND) {
            CandidatePlan ewCand = tryEtherwarpCandidate(
                start, goal, radius, initialView, pricing, req, avoidPacked, refusedPairs, session, world
            );
            best = pickBetter(best, ewCand);
        }
        if (req.hasAotv() && session.checkAbortStatus() == SearchModels.STATUS_FOUND) {
            CandidatePlan aotvCand = tryAotvCandidate(
                start, goal, radius, initialView, pricing, req, avoidPacked, refusedPairs, session, world
            );
            best = pickBetter(best, aotvCand);
        }
        if (req.hasFly() && session.checkAbortStatus() == SearchModels.STATUS_FOUND) {
            CandidatePlan flyCand = tryFlightCandidate(
                start, startFlying, goal, pricing, req, avoidPacked, session, world
            );
            best = pickBetter(best, flyCand);
        }
        if (best == null
            && req.hasWalk()
            && (req.hasEtherwarp() || req.hasAotv() || req.hasFly())
            && session.checkAbortStatus() == SearchModels.STATUS_FOUND) {
            session.enterStage("hybrid anchors");
            best = tryWalkRunupBridge(
                start, goal, radius, initialView, pricing, req, avoidPacked, refusedPairs, session, world
            );
        }
        return best;
    }

    private static CandidatePlan tryWalkCandidate(
        Vec3 start,
        boolean startFlying,
        Vec3 goal,
        float radius,
        LegPricing pricing,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        if (!req.hasWalk() || (startFlying && req.hasFly())) {
            return null;
        }
        session.enterStage("walk segments");
        WalkLeg walkOnly = buildWalkLeg(start, goal, radius, req, avoidPacked, session, world, pricing.walkWeight());
        if (walkOnly == null) {
            return null;
        }
        float extra = pricing.airStartPenalty();
        if (req.hasWalkAtEnd() && walkOnly.distance() > pricing.endWalkLimit()) {
            float over = (float) ((walkOnly.distance() - pricing.endWalkLimit()) / Math.max(1.0F, pricing.endWalkLimit()));
            extra += pricing.endWalkPrice() * over;
        }
        return new CandidatePlan(
            Collections.singletonList(walkOnly.segment()),
            walkOnly.ticks() + extra,
            walkOnly.ticks(),
            0.0F,
            0.0F,
            0.0F
        );
    }

    private static CandidatePlan tryEtherwarpCandidate(
        Vec3 start,
        Vec3 goal,
        float radius,
        Rotation initialView,
        LegPricing pricing,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        Set<SearchModels.BlockPair> refusedPairs,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        session.enterStage("etherwarp anchors");
        TeleportChainPlanner.EtherwarpChainLeg ewLeg = TeleportChainPlanner.planEtherwarpChain(
            start, goal, radius, null, initialView, req, avoidPacked, refusedPairs, session, world
        );
        if (ewLeg == null) {
            return null;
        }
        float scaledTicks = ewLeg.tickCost() * (req.hasWarpAtEnd() ? pricing.warpEndWeight() : 1.0F);
        return finishAfterTeleport(
            ewLeg.segment(), ewLeg.endFeet(), scaledTicks, true, goal, radius, pricing, req, avoidPacked, session, world
        );
    }

    private static CandidatePlan tryAotvCandidate(
        Vec3 start,
        Vec3 goal,
        float radius,
        Rotation initialView,
        LegPricing pricing,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        Set<SearchModels.BlockPair> refusedPairs,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        session.enterStage("aotv teleports");
        TeleportChainPlanner.AotvChainLeg aotvLeg = TeleportChainPlanner.planAotvChain(
            start, goal, radius, initialView, req, avoidPacked, refusedPairs, session, world
        );
        if (aotvLeg == null) {
            return null;
        }
        return finishAfterTeleport(
            aotvLeg.segment(), aotvLeg.endFeet(), aotvLeg.tickCost(), false, goal, radius, pricing, req, avoidPacked, session, world
        );
    }

    private static CandidatePlan tryFlightCandidate(
        Vec3 start,
        boolean startFlying,
        Vec3 goal,
        LegPricing pricing,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        session.enterStage("flight corridor");
        boolean needTakeoff = !startFlying;
        boolean needLand = req.hasWalkAtEnd() || !startFlying;
        FlightPathPlanner.FlightPlanLeg flyLeg = FlightPathPlanner.planFlight(
            start,
            goal,
            needTakeoff,
            needLand,
            req.flyMargin(),
            req.takeoffRise(),
            req.timing(),
            pricing.flyWeight(),
            req.blacklisted(),
            avoidPacked,
            session,
            world
        );
        if (flyLeg == null) {
            return null;
        }
        return new CandidatePlan(
            Collections.singletonList(flyLeg.segment()),
            flyLeg.tickCost(),
            0.0F,
            flyLeg.tickCost(),
            0.0F,
            0.0F
        );
    }

    private static CandidatePlan finishAfterTeleport(
        PathSegment tpSeg,
        Vec3 landedFeet,
        float tpTicks,
        boolean isEtherwarp,
        Vec3 goal,
        float radius,
        LegPricing pricing,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        double acceptRad = Math.max(1.25, radius);
        double remDist = landedFeet.distanceTo(goal);
        List<PathSegment> singleTp = Collections.singletonList(tpSeg);
        if (remDist <= acceptRad && !req.hasWalkAtEnd()) {
            return CandidatePlan.fromTeleport(singleTp, tpTicks, 0.0F, tpTicks, isEtherwarp);
        }

        if (req.hasWalk()) {
            WalkLeg tail = buildWalkLeg(landedFeet, goal, radius, req, avoidPacked, session, world, pricing.walkWeight());
            if (tail != null) {
                List<PathSegment> segs = new ArrayList<>(2);
                segs.add(tpSeg);
                if (tail.segment().getPoints().size() >= 2 || remDist > acceptRad) {
                    segs.add(tail.segment());
                }
                float total = tpTicks + pricing.switchPenalty() + tail.ticks();
                return CandidatePlan.fromTeleport(segs, total, tail.ticks(), tpTicks, isEtherwarp);
            }
        }

        if (remDist <= Math.max(2.5, acceptRad)) {
            return CandidatePlan.fromTeleport(singleTp, tpTicks, 0.0F, tpTicks, isEtherwarp);
        }
        return null;
    }

    private static CandidatePlan tryWalkRunupBridge(
        Vec3 start,
        Vec3 goal,
        float radius,
        Rotation initialView,
        LegPricing pricing,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        Set<SearchModels.BlockPair> refusedPairs,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        float runupBonus = world.getTuningFloat("plan.runup", 3.0F);
        CandidatePlan best = null;

        for (int[] off : RUNUP_ANCHOR_OFFSETS) {
            if (session.checkAbortStatus() != SearchModels.STATUS_FOUND) {
                break;
            }
            SurfaceInfo anchor = world.querySurfaceAtPoint(start.x + off[0], start.y + 2.0, start.z + off[1]);
            if (anchor == null || SearchModels.isExcludedPoint(req.blacklisted(), anchor.getFeet())) {
                continue;
            }
            CandidatePlan cand = evaluateRunupAnchor(
                start, anchor.getFeet(), goal, radius, initialView, runupBonus, pricing, best == null,
                req, avoidPacked, refusedPairs, session, world
            );
            best = pickBetter(best, cand);
        }
        return best;
    }

    private static CandidatePlan evaluateRunupAnchor(
        Vec3 start,
        Vec3 anchorFeet,
        Vec3 goal,
        float radius,
        Rotation initialView,
        float runupBonus,
        LegPricing pricing,
        boolean allowFlightFallback,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        Set<SearchModels.BlockPair> refusedPairs,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world
    ) {
        WalkLeg runup = buildWalkLeg(start, anchorFeet, 0.9F, req, avoidPacked, session, world, pricing.walkWeight());
        if (runup == null) {
            return null;
        }

        CandidatePlan best = null;
        if (req.hasEtherwarp()) {
            TeleportChainPlanner.EtherwarpChainLeg ew = TeleportChainPlanner.planEtherwarpChain(
                anchorFeet, goal, radius, null, initialView, req, avoidPacked, refusedPairs, session, world
            );
            if (ew != null) {
                CandidatePlan tail = finishAfterTeleport(
                    ew.segment(), ew.endFeet(), ew.tickCost(), true, goal, radius, pricing, req, avoidPacked, session, world
                );
                if (tail != null) {
                    List<PathSegment> combined = new ArrayList<>(1 + tail.segments().size());
                    combined.add(runup.segment());
                    combined.addAll(tail.segments());
                    float cost = runup.ticks() + runupBonus + pricing.switchPenalty() + tail.totalCost();
                    best = new CandidatePlan(
                        combined,
                        cost,
                        runup.ticks() + tail.walkTicks(),
                        0.0F,
                        tail.ewTicks(),
                        0.0F
                    );
                }
            }
        }

        if (req.hasFly() && allowFlightFallback && best == null) {
            FlightPathPlanner.FlightPlanLeg fly = FlightPathPlanner.planFlight(
                anchorFeet, goal, true, true, req.flyMargin(), req.takeoffRise(),
                req.timing(), pricing.flyWeight(), req.blacklisted(), avoidPacked, session, world
            );
            if (fly != null) {
                List<PathSegment> combined = List.of(runup.segment(), fly.segment());
                float cost = runup.ticks() + pricing.switchPenalty() + fly.tickCost();
                best = new CandidatePlan(combined, cost, runup.ticks(), fly.tickCost(), 0.0F, 0.0F);
            }
        }
        return best;
    }

    private static WalkLeg buildWalkLeg(
        Vec3 start,
        Vec3 goal,
        float radius,
        SearchModels.HybridPlanRequest req,
        Set<Long> avoidPacked,
        SearchProgressTracker.SearchSession session,
        HyperlaneWorldState world,
        float walkWeight
    ) {
        int remExp = Math.clamp(session.maxExpansions - session.getExpandedCount(), 512, 80_000);
        SearchBudget subBudget = new SearchBudget(0, remExp, 0);
        SearchModels.WalkSearchRequest walkReq = new SearchModels.WalkSearchRequest(
            subBudget,
            start,
            Collections.singletonList(goal),
            radius,
            req.walkCosts(),
            req.smooth(),
            req.smoothRules(),
            req.blacklisted()
        );
        SearchModels.WalkSearchResult res = WalkGraphSearch.runWalkSearch(walkReq, avoidPacked, session, world);
        if (res.statusCode() != SearchModels.STATUS_FOUND || res.rawNodes().isEmpty()) {
            return null;
        }
        float[] times = res.cumulativeTimes();
        float rawTicks = times.length > 0 ? Math.max(1.0F, times[times.length - 1]) : Math.max(1.0F, res.cost() * 3.5F);
        PathSegment.Walk seg = new PathSegment.Walk(
            res.smoothNodes(),
            res.rawNodes(),
            res.jumps(),
            res.timesAsList()
        );
        return new WalkLeg(seg, rawTicks * walkWeight, start.distanceTo(goal));
    }

    private static CandidatePlan pickBetter(CandidatePlan a, CandidatePlan b) {
        if (b == null) {
            return a;
        }
        return (a == null || b.totalCost() < a.totalCost()) ? b : a;
    }

    static void appendSegmentMerged(List<PathSegment> target, PathSegment next) {
        if (next == null) {
            return;
        }
        if (!target.isEmpty()) {
            PathSegment last = target.get(target.size() - 1);
            if (last instanceof PathSegment.Etherwarp prevEw && next instanceof PathSegment.Etherwarp nextEw) {
                List<Object> merged = new ArrayList<>(prevEw.getTeleports().size() + nextEw.getTeleports().size());
                merged.addAll(prevEw.getTeleports());
                merged.addAll(nextEw.getTeleports());
                target.set(target.size() - 1, new PathSegment.Etherwarp(merged));
                return;
            }
            if (last instanceof PathSegment.Aotv prevAotv && next instanceof PathSegment.Aotv nextAotv) {
                List<Object> merged = new ArrayList<>(prevAotv.getTeleports().size() + nextAotv.getTeleports().size());
                merged.addAll(prevAotv.getTeleports());
                merged.addAll(nextAotv.getTeleports());
                target.set(target.size() - 1, new PathSegment.Aotv(merged));
                return;
            }
        }
        target.add(next);
    }

    static Vec3 resolveStageHint(EtherwarpTarget stage) {
        if (stage.center != null) {
            return stage.center;
        }
        if (stage.getBlocks() != null && !stage.getBlocks().isEmpty()) {
            BlockPos bp = (BlockPos) stage.getBlocks().get(0);
            return new Vec3(bp.getX() + 0.5, bp.getY() + 1.0, bp.getZ() + 0.5);
        }
        if (stage.getRegions() != null && !stage.getRegions().isEmpty()) {
            return ((AABB) stage.getRegions().get(0)).getCenter();
        }
        return null;
    }

    static Vec3 extractEndPosition(List<PathSegment> segs, Vec3 fallback) {
        if (segs == null || segs.isEmpty()) {
            return fallback;
        }
        PathSegment last = segs.get(segs.size() - 1);
        if (last instanceof PathSegment.Walk w && !w.getPoints().isEmpty()) {
            return ((PathPoint) w.getPoints().get(w.getPoints().size() - 1)).getFeet();
        }
        if (last instanceof PathSegment.Fly f && !f.getPoints().isEmpty()) {
            return (Vec3) f.getPoints().get(f.getPoints().size() - 1);
        }
        if (last instanceof PathSegment.Etherwarp ew && !ew.getTeleports().isEmpty()) {
            EtherwarpTeleport tp = (EtherwarpTeleport) ew.getTeleports().get(ew.getTeleports().size() - 1);
            BlockPos t = tp.getTarget();
            return new Vec3(t.getX() + 0.5, t.getY() + 1.0, t.getZ() + 0.5);
        }
        if (last instanceof PathSegment.Aotv a && !a.getTeleports().isEmpty()) {
            return ((AotvTeleport) a.getTeleports().get(a.getTeleports().size() - 1)).getFeet();
        }
        return fallback;
    }
}
