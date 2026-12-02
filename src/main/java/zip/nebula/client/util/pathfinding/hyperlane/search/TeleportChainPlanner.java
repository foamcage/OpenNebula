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
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.aotv.AotvLanding;
import zip.nebula.client.util.pathfinding.aotv.AotvTeleport;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathTimingProfile;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpStop;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneBlockEntry;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.rotation.core.Rotation;

public final class TeleportChainPlanner {
   private static final double[][] EW_AIM_SAMPLES = new double[][]{
      {0.5, 0.96, 0.5},
      {0.5, 0.5, 0.5},
      {0.3, 0.85, 0.3},
      {0.7, 0.85, 0.7},
      {0.3, 0.85, 0.7},
      {0.7, 0.85, 0.3},
      {0.5, 0.2, 0.5}
   };

   private static final float[] AOTV_YAW_OFFSETS = new float[]{0.0F, 18.0F, -18.0F, 38.0F, -38.0F, 65.0F, -65.0F};
   private static final float[] AOTV_PITCH_OFFSETS = new float[]{0.0F, -14.0F, 12.0F, -28.0F, 24.0F, -45.0F};

   private TeleportChainPlanner() {
   }

   public record AotvChainLeg(PathSegment.Aotv segment, Vec3 endFeet, float tickCost) {
   }

   public record EtherwarpChainLeg(PathSegment.Etherwarp segment, Vec3 endFeet, float tickCost) {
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

      int aotvDist = req.aotvDistance() > 0 ? req.aotvDistance() : 12;
      double eyeHeight = req.aotvEyeHeight() > 0.2 ? req.aotvEyeHeight() : 1.62;
      double totalDist = startFeet.distanceTo(goalFeet);
      if (totalDist < 2.2) {
         return null;
      }

      PathTimingProfile timing = req.timing();
      float aotvBaseTicks = timing != null && timing.getAotv() > 0.1F ? timing.getAotv() : 4.0F;
      float aimTicks = timing != null ? Math.max(0.0F, timing.getAim()) : 6.0F;
      float perDegTicks = timing != null ? Math.max(0.0F, timing.getPerDegree()) : 0.02F;
      float aotvWeight = req.weights() != null && req.weights().getAotv() > 0.01F ? req.weights().getAotv() : 1.0F;

      AotvTuning tuning = AotvTuning.fromWorld(world);
      double acceptRadius = Math.max(1.5, goalRadius);
      int maxHops = Math.min(20, Math.max(3, (int) Math.ceil(totalDist / Math.max(3.0, aotvDist * 0.55)) + 3));

      Map<Long, AotvNode> bestByCell = new HashMap<>(256);
      PriorityQueue<AotvNode> open = new PriorityQueue<>(Comparator.comparingDouble(n -> n.f));

      long startCell = quantizeAotvCell(startFeet);
      AotvNode root = new AotvNode(startCell, startFeet, initialView, null, 0.0F, (float) (totalDist / aotvDist) * aotvBaseTicks, 0, null);
      bestByCell.put(startCell, root);
      open.add(root);

      AotvNode bestNearGoal = null;
      double bestNearDist = Double.MAX_VALUE;
      int maxExp = Math.min(900, Math.max(120, req.maxAnchors() > 0 ? req.maxAnchors() * 3 : 360));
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

         double dGoal = cur.feet.distanceTo(goalFeet);
         if (cur.hops > 0 && dGoal <= acceptRadius) {
            return buildAotvLeg(cur, world);
         }
         if (cur.hops > 0 && dGoal < bestNearDist && dGoal < totalDist * 0.65) {
            bestNearDist = dGoal;
            bestNearGoal = cur;
         }
         if (cur.hops >= maxHops) {
            continue;
         }

         Vec3 curEye = new Vec3(cur.feet.x, cur.feet.y + eyeHeight, cur.feet.z);
         Rotation toGoalRot = SearchModels.rotationBetween(curEye, new Vec3(goalFeet.x, goalFeet.y + 1.0, goalFeet.z));
         BlockPos fromBlock = BlockPos.containing(cur.feet);

         for (float dYaw : AOTV_YAW_OFFSETS) {
            for (float dPitch : AOTV_PITCH_OFFSETS) {
               Rotation candRot = new Rotation(
                  SearchModels.wrapDegrees(toGoalRot.getYaw() + dYaw),
                  SearchModels.clampPitch(toGoalRot.getPitch() + dPitch)
               );
               if (req.gcdGrid() != null && req.gcdGrid().isEnabled()) {
                  candRot = req.gcdGrid().snap(candRot);
               }

               AotvLanding landing = world.raycastTeleport(cur.feet, eyeHeight, candRot, aotvDist);
               if (landing == null || landing.getFeet() == null) {
                  continue;
               }
               Vec3 nextFeet = landing.getFeet();
               double hopDist = cur.feet.distanceTo(nextFeet);
               if (hopDist < 1.75) {
                  continue;
               }

               BlockPos toBlock = BlockPos.containing(nextFeet);
               if (avoidBlocks != null && avoidBlocks.contains(toBlock.asLong())) {
                  continue;
               }
               if (refusedPairs != null && !refusedPairs.isEmpty()
                  && refusedPairs.contains(new SearchModels.BlockPair(fromBlock, toBlock))) {
                  continue;
               }
               if (SearchModels.isInsideAnyBox(req.noTeleport(), nextFeet, 0.3)
                  || SearchModels.isExcludedPoint(req.blacklisted(), nextFeet)) {
                  continue;
               }
               HyperlaneBlockEntry below = world.getBlockEntryAt(toBlock.below());
               if (below.isLava() || below.isDamageHazard()) {
                  continue;
               }

               float hopCost = priceAotvHop(
                  cur,
                  candRot,
                  landing,
                  hopDist,
                  aotvBaseTicks,
                  aimTicks,
                  perDegTicks,
                  aotvWeight,
                  tuning,
                  world
               );
               float nextG = cur.g + hopCost;
               long cellKey = quantizeAotvCell(nextFeet);
               AotvNode existing = bestByCell.get(cellKey);
               if (existing != null && (existing.closed || existing.g <= nextG + 0.05F)) {
                  continue;
               }

               float h = (float) (nextFeet.distanceTo(goalFeet) / Math.max(4.0, aotvDist)) * aotvBaseTicks * aotvWeight;
               AotvTeleport tp = new AotvTeleport(candRot, nextFeet);
               AotvNode nextNode = new AotvNode(cellKey, nextFeet, candRot, tp, nextG, nextG + h, cur.hops + 1, cur);
               bestByCell.put(cellKey, nextNode);
               open.add(nextNode);
            }
         }
      }

      if (bestNearGoal != null && req.hasWalk()) {
         return buildAotvLeg(bestNearGoal, world);
      }
      return null;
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
      float aotvBaseTicks,
      float aimTicks,
      float perDegTicks,
      float aotvWeight,
      AotvTuning t,
      HyperlaneWorldState world
   ) {
      float ticks = aotvBaseTicks;
      if (prev.hops == 0) {
         ticks += aimTicks * 0.5F;
         if (prev.lastRot != null) {
            float firstTurn = SearchModels.angularDistanceDegrees(prev.lastRot, rot);
            ticks += firstTurn * perDegTicks * t.firstTurn;
         }
         ticks += Math.abs(rot.getPitch()) * 0.015F * t.firstPitch;
      } else if (prev.lastRot != null) {
         float turnDeg = SearchModels.angularDistanceDegrees(prev.lastRot, rot);
         ticks += turnDeg * perDegTicks;
         float normTurn = turnDeg / 90.0F;
         ticks += t.turn90 * (float) Math.pow(normTurn, t.turnPower);

         if (turnDeg >= t.reversalAngle) {
            ticks += t.reversal;
         } else if (prev.parent != null && prev.parent.lastRot != null) {
            float prevYawDelta = SearchModels.wrapDegrees(prev.lastRot.getYaw() - prev.parent.lastRot.getYaw());
            float curYawDelta = SearchModels.wrapDegrees(rot.getYaw() - prev.lastRot.getYaw());
            if (Math.abs(prevYawDelta) >= t.zigzagMin && Math.abs(curYawDelta) >= t.zigzagMin && prevYawDelta * curYawDelta < 0.0F) {
               ticks += t.zigzag;
            }
         }
         ticks += Math.abs(rot.getPitch() - prev.lastRot.getPitch()) * 0.015F * t.pitch;
      }

      if (!landing.isFull()) {
         ticks += t.unsteady;
      }
      if (hopDist < t.shortHopDist) {
         float frac = (float) ((t.shortHopDist - hopDist) / Math.max(1.0F, t.shortHopDist));
         ticks += t.shortHop * frac;
      }

      double room = world.minObstacleClearance(landing.getFeet(), Math.min(3.5, t.roomReach));
      if (room < 0.8) {
         ticks += t.room * (float) (0.8 - room);
      }

      return Math.max(1.0F, ticks * aotvWeight);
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
      if (!req.hasEtherwarp() || session.checkAbortStatus() != SearchModels.STATUS_FOUND) {
         return null;
      }

      double range = req.etherwarpRange() > 2.0 ? req.etherwarpRange() : 57.0;
      double eyeHeight = req.etherwarpEyeHeight() > 0.2 ? req.etherwarpEyeHeight() : 1.54;
      int maxSuccessors = req.etherwarpSuccessors() > 0 ? req.etherwarpSuccessors() : 24;

      PathTimingProfile timing = req.timing();
      float ewBaseTicks = timing != null && timing.getEtherwarp() > 0.1F ? timing.getEtherwarp() : 10.0F;
      float ewAimTicks = timing != null ? Math.max(0.0F, timing.getEwAim()) : 6.0F;
      float ewPerDeg = timing != null ? Math.max(0.0F, timing.getEwPerDegree()) : 0.02F;
      if (req.zpew()) {
         ewBaseTicks *= 0.45F;
      }
      float ewWeight = req.weights() != null && req.weights().getEtherwarp() > 0.01F ? req.weights().getEtherwarp() : 1.0F;
      float ewTurnWeight = world.getTuningFloat("ew.turn", 2.0F);
      float shortWarpPenalty = world.getTuningFloat("plan.short_warp", 16.0F);
      float shortWarpDist = world.getTuningFloat("plan.short_warp_dist", 12.0F);

      if (explicitStage != null) {
         return planSingleStageWarp(
            startFeet,
            explicitStage,
            initialView,
            range,
            eyeHeight,
            ewBaseTicks,
            ewAimTicks,
            ewPerDeg,
            ewWeight,
            ewTurnWeight,
            req,
            avoidBlocks,
            refusedPairs,
            session,
            world
         );
      }

      double directDist = startFeet.distanceTo(goalFeet);
      if (directDist < 3.5) {
         return null;
      }

      double acceptRadius = Math.max(1.75, goalRadius);
      int maxHops = Math.min(8, Math.max(2, (int) Math.ceil(directDist / Math.max(12.0, range * 0.65)) + 2));

      Map<Long, EwNode> bestByBlock = new HashMap<>(128);
      PriorityQueue<EwNode> open = new PriorityQueue<>(Comparator.comparingDouble(n -> n.f));

      BlockPos startBlock = BlockPos.containing(startFeet.x, startFeet.y - 0.1, startFeet.z);
      EwNode root = new EwNode(startBlock.asLong(), startFeet, initialView, null, 0.0F, (float) (directDist / range) * ewBaseTicks, 0, null);
      bestByBlock.put(startBlock.asLong(), root);
      open.add(root);

      EwNode bestPartial = null;
      double bestPartialGoalDist = directDist * 0.7;
      int maxExp = Math.min(240, Math.max(48, req.maxAnchors() > 0 ? req.maxAnchors() : 96));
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

         double dGoal = cur.feet.distanceTo(goalFeet);
         if (cur.hops > 0 && dGoal <= acceptRadius) {
            return buildEwLeg(cur);
         }
         if (cur.hops > 0 && dGoal < bestPartialGoalDist) {
            bestPartialGoalDist = dGoal;
            bestPartial = cur;
         }
         if (cur.hops >= maxHops) {
            continue;
         }

         Vec3 eye = new Vec3(cur.feet.x, cur.feet.y + eyeHeight, cur.feet.z);
         List<BlockPos> candidates = gatherEtherwarpCandidates(
            cur.feet,
            eye,
            goalFeet,
            range,
            maxSuccessors,
            req,
            avoidBlocks,
            world
         );

         BlockPos curStandBlock = BlockPos.containing(cur.feet);
         for (int i = 0, n = candidates.size(); i < n; i++) {
            BlockPos targetBlock = candidates.get(i);
            if (refusedPairs != null && !refusedPairs.isEmpty()
               && refusedPairs.contains(new SearchModels.BlockPair(curStandBlock, targetBlock))) {
               continue;
            }

            EtherwarpTeleport tp = findValidEtherwarpAim(eye, cur.feet, targetBlock, range, cur.lastRot, req.gcdGrid(), world);
            if (tp == null) {
               continue;
            }

            Vec3 landFeet = new Vec3(targetBlock.getX() + 0.5, targetBlock.getY() + 1.0, targetBlock.getZ() + 0.5);
            SurfaceInfo surf = world.querySurfaceAtBlock(targetBlock.above());
            if (surf != null && Math.abs(surf.getFeet().y - landFeet.y) <= 0.6) {
               landFeet = surf.getFeet();
            }

            double warpDist = cur.feet.distanceTo(landFeet);
            float turnDeg = cur.lastRot != null ? SearchModels.angularDistanceDegrees(cur.lastRot, tp.getRotation()) : 15.0F;
            float hopTicks = ewBaseTicks + ewAimTicks + turnDeg * ewPerDeg + (turnDeg / 90.0F) * ewTurnWeight;
            if (warpDist < shortWarpDist) {
               hopTicks += shortWarpPenalty * (float) ((shortWarpDist - warpDist) / Math.max(1.0F, shortWarpDist));
            }
            if (tp.margin < 0.08F) {
               hopTicks += (0.08F - tp.margin) * 25.0F;
            }
            hopTicks *= ewWeight;

            float nextG = cur.g + hopTicks;
            long key = targetBlock.asLong();
            EwNode existing = bestByBlock.get(key);
            if (existing != null && (existing.closed || existing.g <= nextG + 0.05F)) {
               continue;
            }

            float h = (float) (landFeet.distanceTo(goalFeet) / range) * ewBaseTicks * ewWeight;
            EwNode nextNode = new EwNode(key, landFeet, tp.getRotation(), tp, nextG, nextG + h, cur.hops + 1, cur);
            bestByBlock.put(key, nextNode);
            open.add(nextNode);
         }
      }

      if (bestPartial != null && (req.hasWalk() || req.hasAotv() || req.hasFly())) {
         return buildEwLeg(bestPartial);
      }
      return null;
   }

   private static EtherwarpChainLeg planSingleStageWarp(
      Vec3 startFeet,
      EtherwarpTarget stage,
      Rotation initialView,
      double range,
      double eyeHeight,
      float ewBaseTicks,
      float ewAimTicks,
      float ewPerDeg,
      float ewWeight,
      float ewTurnWeight,
      SearchModels.HybridPlanRequest req,
      Set<Long> avoidBlocks,
      Set<SearchModels.BlockPair> refusedPairs,
      SearchProgressTracker.SearchSession session,
      HyperlaneWorldState world
   ) {
      Vec3 eye = new Vec3(startFeet.x, startFeet.y + eyeHeight, startFeet.z);
      List<BlockPos> stageCandidates = collectStageBlocks(stage, eye, range, avoidBlocks, world);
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
         if (refusedPairs != null && refusedPairs.contains(new SearchModels.BlockPair(fromBlock, cand))) {
            continue;
         }
         Vec3 landFeet = new Vec3(cand.getX() + 0.5, cand.getY() + 1.0, cand.getZ() + 0.5);
         if (SearchModels.isInsideAnyBox(req.noTeleport(), landFeet, 0.3)
            || SearchModels.isExcludedPoint(req.blacklisted(), landFeet)) {
            continue;
         }

         EtherwarpTeleport tp = findValidEtherwarpAim(eye, startFeet, cand, range, initialView, req.gcdGrid(), world);
         if (tp == null) {
            continue;
         }

         float turnDeg = initialView != null ? SearchModels.angularDistanceDegrees(initialView, tp.getRotation()) : 12.0F;
         float ticks = (ewBaseTicks + ewAimTicks + turnDeg * ewPerDeg + (turnDeg / 90.0F) * ewTurnWeight) * ewWeight;
         float stageBias = cand.getY() * stage.preferLow;
         if (stage.center != null && stage.preferCenter != 0.0F) {
            stageBias += (float) landFeet.distanceTo(stage.center) * stage.preferCenter;
         }
         float score = ticks + stageBias;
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
            BlockPos bp = (BlockPos) o;
            if (bp != null && seen.add(bp.asLong()) && (avoidBlocks == null || !avoidBlocks.contains(bp.asLong()))) {
               if (Vec3.atCenterOf(bp).distanceToSqr(eye) <= maxSq && world.isEtherwarpLandingValid(bp)) {
                  out.add(bp);
               }
            }
         }
      }

      if (stage.getRegions() != null) {
         for (Object o : stage.getRegions()) {
            AABB box = (AABB) o;
            int minX = (int) Math.floor(box.minX);
            int maxX = (int) Math.floor(box.maxX);
            int minY = (int) Math.floor(box.minY);
            int maxY = (int) Math.floor(box.maxY);
            int minZ = (int) Math.floor(box.minZ);
            int maxZ = (int) Math.floor(box.maxZ);
            for (int x = minX; x <= maxX && out.size() < 96; x++) {
               for (int z = minZ; z <= maxZ && out.size() < 96; z++) {
                  for (int y = minY; y <= maxY && out.size() < 96; y++) {
                     BlockPos bp = new BlockPos(x, y, z);
                     if (seen.add(bp.asLong())
                        && (avoidBlocks == null || !avoidBlocks.contains(bp.asLong()))
                        && Vec3.atCenterOf(bp).distanceToSqr(eye) <= maxSq
                        && world.isEtherwarpLandingValid(bp)) {
                        out.add(bp);
                     }
                  }
               }
            }
         }
      }
      return out;
   }

   private static List<BlockPos> gatherEtherwarpCandidates(
      Vec3 curFeet,
      Vec3 eye,
      Vec3 goalFeet,
      double range,
      int maxSuccessors,
      SearchModels.HybridPlanRequest req,
      Set<Long> avoidBlocks,
      HyperlaneWorldState world
   ) {
      List<ScoredBlock> scored = new ArrayList<>(64);
      Set<Long> seen = new HashSet<>(64);
      double maxSq = range * range;

      // 1. Sample around goal if within range, else sample around point along ray toward goal
      double distToGoal = curFeet.distanceTo(goalFeet);
      List<Vec3> centers = new ArrayList<>(3);
      if (distToGoal <= range + 3.0) {
         centers.add(new Vec3(goalFeet.x, goalFeet.y - 1.0, goalFeet.z));
      }
      if (distToGoal > 10.0) {
         double stepLen = Math.min(range * 0.88, distToGoal);
         Vec3 toward = curFeet.add(goalFeet.subtract(curFeet).normalize().scale(stepLen));
         centers.add(toward);
         if (distToGoal > range) {
            Vec3 mid = curFeet.add(goalFeet.subtract(curFeet).normalize().scale(range * 0.58));
            centers.add(mid);
         }
      }

      for (Vec3 probe : centers) {
         int cx = (int) Math.floor(probe.x);
         int cy = (int) Math.floor(probe.y);
         int cz = (int) Math.floor(probe.z);
         for (int r = 0; r <= 5; r++) {
            for (int dx = -r; dx <= r; dx++) {
               for (int dz = -r; dz <= r; dz++) {
                  if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                     continue;
                  }
                  for (int dy = -3; dy <= 4; dy++) {
                     int bx = cx + dx;
                     int by = cy + dy;
                     int bz = cz + dz;
                     long key = BlockPos.asLong(bx, by, bz);
                     if (!seen.add(key) || (avoidBlocks != null && avoidBlocks.contains(key))) {
                        continue;
                     }
                     Vec3 blockCenter = new Vec3(bx + 0.5, by + 0.5, bz + 0.5);
                     double dEyeSq = eye.distanceToSqr(blockCenter);
                     if (dEyeSq < 9.0 || dEyeSq > maxSq) {
                        continue;
                     }
                     BlockPos bp = new BlockPos(bx, by, bz);
                     if (!world.isEtherwarpLandingValid(bp)) {
                        continue;
                     }
                     Vec3 landFeet = new Vec3(bx + 0.5, by + 1.0, bz + 0.5);
                     if (SearchModels.isInsideAnyBox(req.noTeleport(), landFeet, 0.3)
                        || SearchModels.isExcludedPoint(req.blacklisted(), landFeet)) {
                        continue;
                     }
                     double remDist = landFeet.distanceTo(goalFeet);
                     scored.add(new ScoredBlock(bp, remDist));
                  }
               }
            }
         }
      }

      scored.sort(Comparator.comparingDouble(s -> s.remGoalDist));
      int limit = Math.min(maxSuccessors, scored.size());
      List<BlockPos> out = new ArrayList<>(limit);
      for (int i = 0; i < limit; i++) {
         out.add(scored.get(i).pos);
      }
      return out;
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
      EtherwarpTeleport best = null;
      float bestScore = Float.MAX_VALUE;

      for (double[] sample : EW_AIM_SAMPLES) {
         Vec3 aimPt = new Vec3(
            targetBlock.getX() + sample[0],
            targetBlock.getY() + sample[1],
            targetBlock.getZ() + sample[2]
         );
         if (eye.distanceToSqr(aimPt) > (range + 0.75) * (range + 0.75)) {
            continue;
         }

         Rotation rawRot = SearchModels.rotationBetween(eye, aimPt);
         Rotation snapped = gcdGrid != null && gcdGrid.isEnabled() ? gcdGrid.snap(rawRot) : rawRot;

         EtherwarpStop stop = world.raycastEtherwarp(eye, snapped, range, 0.04F);
         if (stop == null || !stop.isLandable() || !targetBlock.equals(stop.getTarget())) {
            // If GCD snap narrowly missed, try 1-step neighbors
            if (gcdGrid != null && gcdGrid.isEnabled()) {
               snapped = searchNearbyGcdEtherwarpStep(eye, targetBlock, range, snapped, gcdGrid, world);
               if (snapped == null) {
                  continue;
               }
               stop = world.raycastEtherwarp(eye, snapped, range, 0.04F);
               if (stop == null || !stop.isLandable() || !targetBlock.equals(stop.getTarget())) {
                  continue;
               }
            } else {
               continue;
            }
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

   private static Rotation searchNearbyGcdEtherwarpStep(
      Vec3 eye,
      BlockPos targetBlock,
      double range,
      Rotation baseSnap,
      SearchModels.MouseGridSpec gcdGrid,
      HyperlaneWorldState world
   ) {
      int[][] offsets = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, 1}, {1, -1}, {-1, -1}};
      for (int[] off : offsets) {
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

   private static long quantizeAotvCell(Vec3 p) {
      int x = Math.floorDiv((int) Math.floor(p.x), 2);
      int y = Math.floorDiv((int) Math.floor(p.y), 2);
      int z = Math.floorDiv((int) Math.floor(p.z), 2);
      return BlockPos.asLong(x, y, z);
   }

   private record ScoredBlock(BlockPos pos, double remGoalDist) {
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
}
