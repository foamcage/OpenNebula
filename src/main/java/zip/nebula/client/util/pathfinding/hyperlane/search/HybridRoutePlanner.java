package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.pathfinding.search.PlanMix;
import zip.nebula.client.util.pathfinding.search.SearchBudget;
import zip.nebula.client.util.rotation.core.Rotation;

public final class HybridRoutePlanner {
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
         return SearchBinaryCodec.encodeHybridPlanResult(SearchModels.HybridPlanResult.empty(SearchModels.STATUS_EXHAUSTED, 0));
      }

      stored.mergeFailures(replanReq.avoidBlocks(), replanReq.refusedPairs(), replanReq.fresh());
      List<BlockPos> mergedAvoid = stored.snapshotAvoid();
      Set<SearchModels.BlockPair> mergedRefused = stored.snapshotRefused();

      boolean startFlying = replanReq.motionCode() == SearchModels.MOTION_FLYING;
      Vec3 startPos = replanReq.from();
      if (replanReq.motionCode() == SearchModels.MOTION_FALLING && !stored.baseRequest.hasFly()) {
         SurfaceInfo landed = WalkGraphSearch.snapSurface(startPos, world);
         if (landed != null) {
            startPos = landed.getFeet();
         }
      }

      SearchModels.HybridPlanRequest updatedReq = stored.baseRequest.withStartAndGoal(
         replanReq.budget(),
         startPos,
         startFlying,
         stored.baseRequest.goal(),
         mergedAvoid
      );

      SearchProgressTracker.SearchSession session = SearchProgressTracker.startSession(replanReq.budget(), "replan");
      try {
         Set<Long> avoidPacked = packBlockSet(mergedAvoid);
         SearchModels.HybridPlanResult result = computeMultiModalPlan(
            updatedReq,
            avoidPacked,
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

   public static byte[] executeOpcode15(byte[] payload, HyperlaneWorldState world) {
      if (payload == null || world == null) {
         return SearchBinaryCodec.NOT_READY_BYTES;
      }
      SearchModels.RetargetPosRequest retarget = SearchBinaryCodec.decodeRetargetPosRequest(payload);
      SearchModels.StoredHybridPlan stored = SearchModels.PlanCache.get(retarget.planId());
      if (stored == null) {
         return SearchBinaryCodec.encodeHybridPlanResult(SearchModels.HybridPlanResult.empty(SearchModels.STATUS_EXHAUSTED, 0));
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
         Set<Long> avoidPacked = packBlockSet(mergedAvoid);
         Rotation initialView = updatedReq.gcdGrid() != null ? updatedReq.gcdGrid().origin() : null;
         SearchModels.HybridPlanResult result = computeMultiModalPlan(
            updatedReq,
            avoidPacked,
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
         int planId = SearchBinaryCodec.readIntLE(payload, 0);
         SearchModels.PlanCache.remove(planId);
      }
      return new byte[0];
   }

   private record CandidatePlan(
      List<PathSegment> segments,
      float totalCost,
      float walkTicks,
      float flyTicks,
      float ewTicks,
      float aotvTicks
   ) {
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

      // If explicit Etherwarp stages are provided, solve stage-by-stage first, then final leg to goal
      if (req.stages() != null && !req.stages().isEmpty()) {
         session.enterStage("staged route");
         CandidatePlan staged = solveStagedRoute(req, avoidPacked, refusedPairs, initialView, session, world);
         if (staged != null && !staged.segments.isEmpty()) {
            return new SearchModels.HybridPlanResult(
               SearchModels.STATUS_FOUND,
               staged.totalCost,
               session.getExpandedCount(),
               staged.segments,
               staged.toPlanMix()
            );
         }
         int statusAfterStages = session.checkAbortStatus();
         if (statusAfterStages != SearchModels.STATUS_FOUND) {
            return SearchModels.HybridPlanResult.empty(statusAfterStages, session.getExpandedCount());
         }
      }

      CandidatePlan best = solvePointToPoint(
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
      if (best == null || best.segments.isEmpty()) {
         int failCode = endAbort != SearchModels.STATUS_FOUND ? endAbort : SearchModels.STATUS_EXHAUSTED;
         return SearchModels.HybridPlanResult.empty(failCode, session.getExpandedCount());
      }

      return new SearchModels.HybridPlanResult(
         SearchModels.STATUS_FOUND,
         best.totalCost,
         session.getExpandedCount(),
         best.segments,
         best.toPlanMix()
      );
   }

   private static CandidatePlan solveStagedRoute(
      SearchModels.HybridPlanRequest req,
      Set<Long> avoidPacked,
      Set<SearchModels.BlockPair> refusedPairs,
      Rotation initialView,
      SearchProgressTracker.SearchSession session,
      HyperlaneWorldState world
   ) {
      List<PathSegment> allSegments = new ArrayList<>();
      float totalCost = 0.0F;
      float walkT = 0.0F;
      float flyT = 0.0F;
      float ewT = 0.0F;
      float aotvT = 0.0F;

      Vec3 curFeet = req.start();
      boolean curFlying = req.startFlying();
      Rotation curView = initialView;
      float switchPenalty = world.getTuningFloat("plan.switch", 3.0F);

      for (EtherwarpTarget stage : req.stages()) {
         if (session.checkAbortStatus() != SearchModels.STATUS_FOUND) {
            return null;
         }
         TeleportChainPlanner.EtherwarpChainLeg directStage = TeleportChainPlanner.planEtherwarpChain(
            curFeet,
            req.goal(),
            0.0,
            stage,
            curView,
            req,
            avoidPacked,
            refusedPairs,
            session,
            world
         );
         if (directStage != null) {
            if (!allSegments.isEmpty()) {
               totalCost += switchPenalty;
            }
            appendSegmentMerged(allSegments, directStage.segment());
            totalCost += directStage.tickCost();
            ewT += directStage.tickCost();
            curFeet = directStage.endFeet();
            curFlying = false;
            List<?> tps = directStage.segment().getTeleports();
            if (!tps.isEmpty()) {
               curView = ((EtherwarpTeleport) tps.get(tps.size() - 1)).getRotation();
            }
            continue;
         }

         // Otherwise walk/fly toward stage center or first block, then Etherwarp onto stage
         Vec3 stageHint = resolveStageHint(stage);
         if (stageHint == null) {
            return null;
         }
         CandidatePlan approach = solvePointToPoint(
            curFeet,
            curFlying,
            stageHint,
            Math.max(4.0F, (float) (req.etherwarpRange() * 0.5)),
            req,
            avoidPacked,
            refusedPairs,
            curView,
            session,
            world
         );
         if (approach == null || approach.segments.isEmpty()) {
            return null;
         }
         for (PathSegment s : approach.segments) {
            appendSegmentMerged(allSegments, s);
         }
         totalCost += approach.totalCost + switchPenalty;
         walkT += approach.walkTicks;
         flyT += approach.flyTicks;
         ewT += approach.ewTicks;
         aotvT += approach.aotvTicks;
         curFeet = extractEndPosition(approach.segments, curFeet);
         curFlying = false;

         TeleportChainPlanner.EtherwarpChainLeg retryStage = TeleportChainPlanner.planEtherwarpChain(
            curFeet,
            req.goal(),
            0.0,
            stage,
            curView,
            req,
            avoidPacked,
            refusedPairs,
            session,
            world
         );
         if (retryStage != null) {
            appendSegmentMerged(allSegments, retryStage.segment());
            totalCost += retryStage.tickCost();
            ewT += retryStage.tickCost();
            curFeet = retryStage.endFeet();
         }
      }

      if (curFeet.distanceTo(req.goal()) > Math.max(1.0F, req.radius())) {
         CandidatePlan tail = solvePointToPoint(
            curFeet,
            curFlying,
            req.goal(),
            req.radius(),
            req,
            avoidPacked,
            refusedPairs,
            curView,
            session,
            world
         );
         if (tail == null || tail.segments.isEmpty()) {
            return null;
         }
         for (PathSegment s : tail.segments) {
            appendSegmentMerged(allSegments, s);
         }
         totalCost += tail.totalCost + (allSegments.isEmpty() ? 0.0F : switchPenalty);
         walkT += tail.walkTicks;
         flyT += tail.flyTicks;
         ewT += tail.ewTicks;
         aotvT += tail.aotvTicks;
      }

      return new CandidatePlan(allSegments, totalCost, walkT, flyT, ewT, aotvT);
   }

   private static CandidatePlan solvePointToPoint(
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
      float switchPenalty = world.getTuningFloat("plan.switch", 3.0F);
      float endWalkLimit = world.getTuningFloat("plan.end_walk", 24.0F);
      float endWalkPrice = world.getTuningFloat("plan.end_walk_price", 10.0F);
      float airStartPenalty = startFlying && !req.hasFly() ? world.getTuningFloat("plan.air_start", 4.0F) : 0.0F;
      float walkWeight = req.weights() != null && req.weights().getWalk() > 0.01F ? req.weights().getWalk() : 1.0F;
      float flyWeight = req.weights() != null && req.weights().getFly() > 0.01F ? req.weights().getFly() : 1.0F;
      float warpEndWeight = req.weights() != null && req.weights().getWarpAtEnd() > 0.01F ? req.weights().getWarpAtEnd() : 1.0F;

      CandidatePlan best = null;

      // 1. Walk candidate (when walk mode enabled and not forced to stay flying)
      if (req.hasWalk() && (!startFlying || !req.hasFly())) {
         session.enterStage("walk segments");
         WalkLeg walkOnly = buildWalkLeg(start, goal, radius, req, avoidPacked, session, world, walkWeight);
         if (walkOnly != null) {
            float extra = airStartPenalty;
            if (req.hasWalkAtEnd() && walkOnly.distance > endWalkLimit) {
               extra += endWalkPrice * (float) ((walkOnly.distance - endWalkLimit) / Math.max(1.0F, endWalkLimit));
            }
            CandidatePlan cand = new CandidatePlan(
               Collections.singletonList(walkOnly.segment),
               walkOnly.ticks + extra,
               walkOnly.ticks,
               0.0F,
               0.0F,
               0.0F
            );
            best = pickBetter(best, cand);
         }
      }

      // 2. Etherwarp chain (+ optional Walk / AOTV tail to exact goal)
      if (req.hasEtherwarp() && session.checkAbortStatus() == SearchModels.STATUS_FOUND) {
         session.enterStage("etherwarp anchors");
         TeleportChainPlanner.EtherwarpChainLeg ewLeg = TeleportChainPlanner.planEtherwarpChain(
            start,
            goal,
            radius,
            null,
            initialView,
            req,
            avoidPacked,
            refusedPairs,
            session,
            world
         );
         if (ewLeg != null) {
            CandidatePlan cand = finishAfterTeleport(
               ewLeg.segment(),
               ewLeg.endFeet(),
               ewLeg.tickCost() * (req.hasWarpAtEnd() ? warpEndWeight : 1.0F),
               true,
               goal,
               radius,
               switchPenalty,
               walkWeight,
               req,
               avoidPacked,
               session,
               world
            );
            best = pickBetter(best, cand);
         }
      }

      // 3. AOTV chain (+ optional Walk tail to exact goal)
      if (req.hasAotv() && session.checkAbortStatus() == SearchModels.STATUS_FOUND) {
         session.enterStage("aotv teleports");
         TeleportChainPlanner.AotvChainLeg aotvLeg = TeleportChainPlanner.planAotvChain(
            start,
            goal,
            radius,
            initialView,
            req,
            avoidPacked,
            refusedPairs,
            session,
            world
         );
         if (aotvLeg != null) {
            CandidatePlan cand = finishAfterTeleport(
               aotvLeg.segment(),
               aotvLeg.endFeet(),
               aotvLeg.tickCost(),
               false,
               goal,
               radius,
               switchPenalty,
               walkWeight,
               req,
               avoidPacked,
               session,
               world
            );
            best = pickBetter(best, cand);
         }
      }

      // 4. Flight corridor (+ optional Walk tail if walkAtEnd requested)
      if (req.hasFly() && session.checkAbortStatus() == SearchModels.STATUS_FOUND) {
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
            flyWeight,
            req.blacklisted(),
            avoidPacked,
            session,
            world
         );
         if (flyLeg != null) {
            CandidatePlan cand = new CandidatePlan(
               Collections.singletonList(flyLeg.segment()),
               flyLeg.tickCost(),
               0.0F,
               flyLeg.tickCost(),
               0.0F,
               0.0F
            );
            best = pickBetter(best, cand);
         }
      }

      // 5. Walk runup -> Etherwarp / AOTV bridge when direct line from start was occluded around a corner
      if (best == null
         && req.hasWalk()
         && (req.hasEtherwarp() || req.hasAotv() || req.hasFly())
         && session.checkAbortStatus() == SearchModels.STATUS_FOUND) {
         session.enterStage("hybrid anchors");
         best = tryWalkRunupBridge(
            start,
            goal,
            radius,
            req,
            avoidPacked,
            refusedPairs,
            initialView,
            switchPenalty,
            walkWeight,
            flyWeight,
            session,
            world
         );
      }

      return best;
   }

   private static CandidatePlan finishAfterTeleport(
      PathSegment tpSeg,
      Vec3 landedFeet,
      float tpTicks,
      boolean isEtherwarp,
      Vec3 goal,
      float radius,
      float switchPenalty,
      float walkWeight,
      SearchModels.HybridPlanRequest req,
      Set<Long> avoidPacked,
      SearchProgressTracker.SearchSession session,
      HyperlaneWorldState world
   ) {
      double acceptRad = Math.max(1.25, radius);
      double remDist = landedFeet.distanceTo(goal);
      if (remDist <= acceptRad && !req.hasWalkAtEnd()) {
         return new CandidatePlan(
            Collections.singletonList(tpSeg),
            tpTicks,
            0.0F,
            0.0F,
            isEtherwarp ? tpTicks : 0.0F,
            isEtherwarp ? 0.0F : tpTicks
         );
      }

      if (req.hasWalk()) {
         WalkLeg tail = buildWalkLeg(landedFeet, goal, radius, req, avoidPacked, session, world, walkWeight);
         if (tail != null) {
            List<PathSegment> segs = new ArrayList<>(2);
            segs.add(tpSeg);
            if (tail.segment.getPoints().size() >= 2 || remDist > acceptRad) {
               segs.add(tail.segment);
            }
            float total = tpTicks + switchPenalty + tail.ticks;
            return new CandidatePlan(
               segs,
               total,
               tail.ticks,
               0.0F,
               isEtherwarp ? tpTicks : 0.0F,
               isEtherwarp ? 0.0F : tpTicks
            );
         }
      }

      return remDist <= Math.max(2.5, acceptRad)
         ? new CandidatePlan(
            Collections.singletonList(tpSeg),
            tpTicks,
            0.0F,
            0.0F,
            isEtherwarp ? tpTicks : 0.0F,
            isEtherwarp ? 0.0F : tpTicks
         )
         : null;
   }

   private static CandidatePlan tryWalkRunupBridge(
      Vec3 start,
      Vec3 goal,
      float radius,
      SearchModels.HybridPlanRequest req,
      Set<Long> avoidPacked,
      Set<SearchModels.BlockPair> refusedPairs,
      Rotation initialView,
      float switchPenalty,
      float walkWeight,
      float flyWeight,
      SearchProgressTracker.SearchSession session,
      HyperlaneWorldState world
   ) {
      float runupBonus = world.getTuningFloat("plan.runup", 3.0F);
      int[][] anchorOffsets = new int[][]{{5, 0}, {-5, 0}, {0, 5}, {0, -5}, {4, 4}, {-4, 4}, {4, -4}, {-4, -4}};
      CandidatePlan best = null;

      for (int[] off : anchorOffsets) {
         if (session.checkAbortStatus() != SearchModels.STATUS_FOUND) {
            break;
         }
         SurfaceInfo anchor = world.querySurfaceAtPoint(start.x + off[0], start.y + 2.0, start.z + off[1]);
         if (anchor == null) {
            continue;
         }
         Vec3 anchorFeet = anchor.getFeet();
         if (SearchModels.isExcludedPoint(req.blacklisted(), anchorFeet)) {
            continue;
         }

         WalkLeg runup = buildWalkLeg(start, anchorFeet, 0.9F, req, avoidPacked, session, world, walkWeight);
         if (runup == null) {
            continue;
         }

         if (req.hasEtherwarp()) {
            TeleportChainPlanner.EtherwarpChainLeg ew = TeleportChainPlanner.planEtherwarpChain(
               anchorFeet,
               goal,
               radius,
               null,
               initialView,
               req,
               avoidPacked,
               refusedPairs,
               session,
               world
            );
            if (ew != null) {
               CandidatePlan tailPlan = finishAfterTeleport(
                  ew.segment(),
                  ew.endFeet(),
                  ew.tickCost(),
                  true,
                  goal,
                  radius,
                  switchPenalty,
                  walkWeight,
                  req,
                  avoidPacked,
                  session,
                  world
               );
               if (tailPlan != null) {
                  List<PathSegment> combined = new ArrayList<>(1 + tailPlan.segments.size());
                  combined.add(runup.segment);
                  combined.addAll(tailPlan.segments);
                  float cost = runup.ticks + runupBonus + switchPenalty + tailPlan.totalCost;
                  best = pickBetter(
                     best,
                     new CandidatePlan(combined, cost, runup.ticks + tailPlan.walkTicks, 0.0F, tailPlan.ewTicks, 0.0F)
                  );
               }
            }
         }

         if (req.hasFly() && best == null) {
            FlightPathPlanner.FlightPlanLeg fly = FlightPathPlanner.planFlight(
               anchorFeet,
               goal,
               true,
               true,
               req.flyMargin(),
               req.takeoffRise(),
               req.timing(),
               flyWeight,
               req.blacklisted(),
               avoidPacked,
               session,
               world
            );
            if (fly != null) {
               List<PathSegment> combined = List.of(runup.segment, fly.segment());
               float cost = runup.ticks + switchPenalty + fly.tickCost();
               best = pickBetter(best, new CandidatePlan(combined, cost, runup.ticks, fly.tickCost(), 0.0F, 0.0F));
            }
         }
      }

      return best;
   }

   private record WalkLeg(PathSegment.Walk segment, float ticks, double distance) {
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
      int remExp = Math.max(512, Math.min(80_000, session.maxExpansions - session.getExpandedCount()));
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
      double dist = start.distanceTo(goal);
      return new WalkLeg(seg, rawTicks * walkWeight, dist);
   }

   private static CandidatePlan pickBetter(CandidatePlan a, CandidatePlan b) {
      if (b == null) {
         return a;
      }
      if (a == null || b.totalCost < a.totalCost) {
         return b;
      }
      return a;
   }

   private static void appendSegmentMerged(List<PathSegment> target, PathSegment next) {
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

   private static Vec3 resolveStageHint(EtherwarpTarget stage) {
      if (stage.center != null) {
         return stage.center;
      }
      if (stage.getBlocks() != null && !stage.getBlocks().isEmpty()) {
         BlockPos bp = (BlockPos) stage.getBlocks().get(0);
         return new Vec3(bp.getX() + 0.5, bp.getY() + 1.0, bp.getZ() + 0.5);
      }
      if (stage.getRegions() != null && !stage.getRegions().isEmpty()) {
         return ((net.minecraft.world.phys.AABB) stage.getRegions().get(0)).getCenter();
      }
      return null;
   }

   private static Vec3 extractEndPosition(List<PathSegment> segs, Vec3 fallback) {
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
         return ((zip.nebula.client.util.pathfinding.aotv.AotvTeleport) a.getTeleports().get(a.getTeleports().size() - 1)).getFeet();
      }
      return fallback;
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
