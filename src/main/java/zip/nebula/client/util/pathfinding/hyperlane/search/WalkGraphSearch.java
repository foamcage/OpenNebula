package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneBlockEntry;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;

public final class WalkGraphSearch {
   private static final int ARRIVE_WALK = 0;
   private static final int ARRIVE_STEP = 1;
   private static final int ARRIVE_JUMP = 2;
   private static final int ARRIVE_DROP = 3;
   private static final int ARRIVE_PARKOUR = 4;
   private static final int ARRIVE_SWIM_CLIMB = 5;

   private static final int FLAG_LIQUIDLIKE = 0x0001;
   private static final int FLAG_LIQUID = 0x0002;
   private static final int FLAG_WATER_SWIM = 0x0004;
   private static final int FLAG_CLIMBABLE = 0x0020;
   private static final int FLAG_SNEAK = 0x0200;

   private static final int FEATURE_EDGE = 0x01;
   private static final int FEATURE_SNEAK_SLOW = 0x10;

   private static final int[][] SNAP_OFFSETS = new int[][]{
      {0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
   };

   private WalkGraphSearch() {
   }

   public static byte[] executeOpcode9(byte[] payload, HyperlaneWorldState world) {
      if (payload == null || world == null || !world.isPaletteLoaded() && world.getLoadedChunkCount() <= 0) {
         // Still allow live ClientLevel fallback when querySurfaceAtPoint works; check world null first
         if (payload == null || world == null) {
            return SearchBinaryCodec.NOT_READY_BYTES;
         }
      }
      SearchModels.WalkSearchRequest req = SearchBinaryCodec.decodeWalkSearchRequest(payload);
      SearchProgressTracker.SearchSession session = SearchProgressTracker.startSession(req.budget(), "walk search");
      try {
         SearchModels.WalkSearchResult result = runWalkSearch(req, Collections.emptySet(), session, world);
         return SearchBinaryCodec.encodeWalkSearchResult(result);
      } finally {
         SearchProgressTracker.finishSession(session);
      }
   }

   public static SearchModels.WalkSearchResult runWalkSearch(
      SearchModels.WalkSearchRequest req,
      Set<Long> extraAvoidPacked,
      SearchProgressTracker.SearchSession session,
      HyperlaneWorldState world
   ) {
      int abort = session.checkAbortStatus();
      if (abort != SearchModels.STATUS_FOUND) {
         return SearchModels.WalkSearchResult.empty(abort, session.getExpandedCount());
      }
      if (req.goals() == null || req.goals().isEmpty()) {
         return SearchModels.WalkSearchResult.empty(SearchModels.STATUS_EXHAUSTED, session.getExpandedCount());
      }

      SurfaceInfo startSurf = snapSurface(req.start(), world);
      if (startSurf == null) {
         return SearchModels.WalkSearchResult.empty(SearchModels.STATUS_EXHAUSTED, session.getExpandedCount());
      }

      List<GoalSpec> goalSpecs = resolveGoals(req.goals(), req.radius(), world);
      if (goalSpecs.isEmpty()) {
         return SearchModels.WalkSearchResult.empty(SearchModels.STATUS_EXHAUSTED, session.getExpandedCount());
      }

      WalkCosts costs = req.costs() != null ? req.costs() : world.getMovementProfile();
      if (costs == null) {
         costs = new WalkCosts();
      }

      WalkTuning tuning = WalkTuning.fromWorld(world, costs);
      NodeArena arena = new NodeArena(1024);
      OpenMinHeap openHeap = new OpenMinHeap(1024);
      LongIntMap nodeByPos = new LongIntMap(2048);
      List<ParkourJump> recordedJumps = new ArrayList<>();

      BlockPos startBlock = startSurf.getBlock();
      long startKey = startBlock.asLong();
      int startFlags = derivePointFlags(startSurf, world);
      float h0 = computeHeuristic(startSurf.getFeet(), goalSpecs);
      int startIdx = arena.allocate(
         startKey,
         startBlock.getX(),
         startBlock.getY(),
         startBlock.getZ(),
         startSurf.getFeet(),
         0.0F,
         h0,
         -1,
         ARRIVE_WALK,
         startFlags,
         0,
         -1
      );
      nodeByPos.put(startKey, startIdx);
      openHeap.push(startIdx, h0);

      Set<Long> avoidBlockSet = extraAvoidPacked != null ? extraAvoidPacked : Collections.emptySet();

      while (!openHeap.isEmpty()) {
         int curIdx = openHeap.popMin();
         if (arena.closed[curIdx]) {
            continue;
         }
         arena.closed[curIdx] = true;

         Vec3 curFeet = new Vec3(arena.feetX[curIdx], arena.feetY[curIdx], arena.feetZ[curIdx]);
         long curPacked = arena.packedPos[curIdx];

         if (matchesAnyGoal(curPacked, curFeet, goalSpecs)) {
            return reconstructFoundResult(curIdx, arena, recordedJumps, req, costs, session.getExpandedCount(), world);
         }

         int stepStatus = session.stepExpansion();
         if (stepStatus != SearchModels.STATUS_FOUND) {
            return SearchModels.WalkSearchResult.empty(stepStatus, session.getExpandedCount());
         }

         BlockPos curBlock = new BlockPos(arena.bx[curIdx], arena.by[curIdx], arena.bz[curIdx]);
         float curG = arena.gScore[curIdx];

         // 1. Standard walk graph edges from HyperlaneWorldState
         List<NativePathfinderBridge.EdgeInfo> edges = world.getWalkGraphEdges(curBlock, costs);
         Set<Long> visitedDirectNeighbors = edges.isEmpty() ? Collections.emptySet() : new HashSet<>(edges.size() * 2);

         for (int eIdx = 0, eCount = edges.size(); eIdx < eCount; eIdx++) {
            NativePathfinderBridge.EdgeInfo edge = edges.get(eIdx);
            BlockPos toBlock = edge.getTo();
            long toKey = toBlock.asLong();
            visitedDirectNeighbors.add(toKey);
            if (avoidBlockSet.contains(toKey)) {
               continue;
            }
            int existing = nodeByPos.get(toKey);
            if (existing >= 0 && arena.closed[existing]) {
               continue;
            }

            SurfaceInfo toSurf = world.querySurfaceAtBlock(toBlock);
            Vec3 toFeet = toSurf != null
               ? toSurf.getFeet()
               : new Vec3(toBlock.getX() + 0.5, curFeet.y + edge.getRise(), toBlock.getZ() + 0.5);

            if (SearchModels.isExcludedPoint(req.avoid(), toFeet)) {
               continue;
            }

            int toFlags = toSurf != null ? derivePointFlags(toSurf, world) : derivePointFlagsFromBlock(toBlock, world);
            int arrive = classifyArriveKind(curFeet, toFeet, arena.flags[curIdx], toFlags, edge.getKind(), tuning.stepHeight);
            int features = deriveFeatures(arrive, toFlags);
            float stepCost = computeEdgeCost(curIdx, arena, curFeet, toBlock, toFeet, toFlags, arrive, req.avoid(), tuning, world);
            if (!Float.isFinite(stepCost)) {
               continue;
            }

            relaxNeighbor(
               curIdx,
               curG + stepCost,
               toKey,
               toBlock,
               toFeet,
               arrive,
               toFlags,
               features,
               -1,
               goalSpecs,
               arena,
               nodeByPos,
               openHeap
            );
         }

         // 2. Vertical swim / climbable transitions if standing in water or on ladder/vine
         if ((arena.flags[curIdx] & (FLAG_LIQUID | FLAG_CLIMBABLE)) != 0) {
            expandVerticalColumn(
               curIdx,
               curBlock,
               curFeet,
               curG,
               avoidBlockSet,
               visitedDirectNeighbors,
               req.avoid(),
               goalSpecs,
               tuning,
               arena,
               nodeByPos,
               openHeap,
               world
            );
         }

         // 3. Parkour jumps across air / liquid / drop gaps when enabled
         if (tuning.parkourEnabled && (arena.flags[curIdx] & (FLAG_LIQUID | FLAG_CLIMBABLE)) == 0) {
            Vec3 approachDir = resolveApproachDir(curIdx, arena);
            List<ParkourSimulator.EvaluatedJump> jumps = ParkourSimulator.expandParkourJumps(
               curBlock,
               curFeet,
               approachDir,
               costs,
               req.avoid(),
               world
            );
            for (int j = 0, jn = jumps.size(); j < jn; j++) {
               ParkourSimulator.EvaluatedJump ej = jumps.get(j);
               BlockPos landBlock = ej.landingBlock();
               long landKey = landBlock.asLong();
               if (visitedDirectNeighbors.contains(landKey) || avoidBlockSet.contains(landKey)) {
                  continue;
               }
               int existing = nodeByPos.get(landKey);
               if (existing >= 0 && arena.closed[existing]) {
                  continue;
               }
               SurfaceInfo landSurf = ej.landingSurface();
               int landFlags = derivePointFlags(landSurf, world);
               int jumpRecIdx = recordedJumps.size();
               recordedJumps.add(ej.jump());

               relaxNeighbor(
                  curIdx,
                  curG + ej.totalCost(),
                  landKey,
                  landBlock,
                  ej.jump().getLandingFeet(),
                  ARRIVE_PARKOUR,
                  landFlags,
                  FEATURE_EDGE,
                  jumpRecIdx,
                  goalSpecs,
                  arena,
                  nodeByPos,
                  openHeap
               );
            }
         }
      }

      return SearchModels.WalkSearchResult.empty(SearchModels.STATUS_EXHAUSTED, session.getExpandedCount());
   }

   private static void expandVerticalColumn(
      int curIdx,
      BlockPos curBlock,
      Vec3 curFeet,
      float curG,
      Set<Long> avoidBlockSet,
      Set<Long> visited,
      List<SpatialRegion> avoidRegions,
      List<GoalSpec> goals,
      WalkTuning tuning,
      NodeArena arena,
      LongIntMap nodeByPos,
      OpenMinHeap openHeap,
      HyperlaneWorldState world
   ) {
      int[] dys = new int[]{1, -1};
      for (int dy : dys) {
         BlockPos nextPos = curBlock.offset(0, dy, 0);
         long key = nextPos.asLong();
         if (visited.contains(key) || avoidBlockSet.contains(key)) {
            continue;
         }
         HyperlaneBlockEntry entry = world.getBlockEntryAt(nextPos);
         if (!entry.isWater() && !entry.isClimbable() && !entry.isBubbleUp() && !entry.isBubbleDown()) {
            continue;
         }
         Vec3 nextFeet = new Vec3(nextPos.getX() + 0.5, nextPos.getY(), nextPos.getZ() + 0.5);
         if (!world.isPassableBody(nextFeet.x, nextFeet.y + 0.02, nextFeet.z, 0.6, 1.8)) {
            continue;
         }
         if (SearchModels.isExcludedPoint(avoidRegions, nextFeet)) {
            continue;
         }
         int flags = derivePointFlagsFromBlock(nextPos, world);
         float cost = entry.isClimbable() ? 1.85F : Math.max(1.1F, 1.4F / Math.max(0.2F, tuning.liquidStep));
         relaxNeighbor(
            curIdx,
            curG + cost,
            key,
            nextPos,
            nextFeet,
            ARRIVE_SWIM_CLIMB,
            flags,
            0,
            -1,
            goals,
            arena,
            nodeByPos,
            openHeap
         );
      }
   }

   private static void relaxNeighbor(
      int parentIdx,
      float tentativeG,
      long toKey,
      BlockPos toBlock,
      Vec3 toFeet,
      int arrive,
      int flags,
      int features,
      int jumpRecIdx,
      List<GoalSpec> goalSpecs,
      NodeArena arena,
      LongIntMap nodeByPos,
      OpenMinHeap openHeap
   ) {
      int existing = nodeByPos.get(toKey);
      if (existing < 0) {
         float h = computeHeuristic(toFeet, goalSpecs);
         float f = tentativeG + h;
         int newIdx = arena.allocate(
            toKey,
            toBlock.getX(),
            toBlock.getY(),
            toBlock.getZ(),
            toFeet,
            tentativeG,
            f,
            parentIdx,
            arrive,
            flags,
            features,
            jumpRecIdx
         );
         nodeByPos.put(toKey, newIdx);
         openHeap.push(newIdx, f);
      } else if (!arena.closed[existing] && tentativeG + 1.0E-5F < arena.gScore[existing]) {
         float h = arena.fScore[existing] - arena.gScore[existing];
         float newF = tentativeG + h;
         arena.gScore[existing] = tentativeG;
         arena.fScore[existing] = newF;
         arena.parent[existing] = parentIdx;
         arena.arrive[existing] = arrive;
         arena.flags[existing] = flags;
         arena.features[existing] = features;
         arena.feetX[existing] = toFeet.x;
         arena.feetY[existing] = toFeet.y;
         arena.feetZ[existing] = toFeet.z;
         arena.jumpIdx[existing] = jumpRecIdx;
         openHeap.push(existing, newF);
      }
   }

   private static SearchModels.WalkSearchResult reconstructFoundResult(
      int goalNodeIdx,
      NodeArena arena,
      List<ParkourJump> recordedJumps,
      SearchModels.WalkSearchRequest req,
      WalkCosts costs,
      int expanded,
      HyperlaneWorldState world
   ) {
      int chainLen = 0;
      for (int cur = goalNodeIdx; cur >= 0; cur = arena.parent[cur]) {
         chainLen++;
      }

      PathPoint[] rawArr = new PathPoint[chainLen];
      int[] nodeChain = new int[chainLen];
      int writePos = chainLen - 1;
      for (int cur = goalNodeIdx; cur >= 0; cur = arena.parent[cur]) {
         nodeChain[writePos] = cur;
         BlockPos bp = new BlockPos(arena.bx[cur], arena.by[cur], arena.bz[cur]);
         Vec3 feet = new Vec3(arena.feetX[cur], arena.feetY[cur], arena.feetZ[cur]);
         int features = arena.features[cur];
         // Mark takeoff before parkour or steep drop with edge feature bit
         rawArr[writePos] = new PathPoint(bp, feet, arena.flags[cur], arena.arrive[cur], features);
         writePos--;
      }

      List<ParkourJump> finalJumps = new ArrayList<>();
      for (int i = 1; i < chainLen; i++) {
         int nodeIdx = nodeChain[i];
         int jRec = arena.jumpIdx[nodeIdx];
         if (jRec >= 0 && jRec < recordedJumps.size()) {
            ParkourJump proto = recordedJumps.get(jRec);
            ParkourJump bound = new ParkourJump(
               i,
               proto.getTakeoff(),
               proto.getLandingFeet(),
               proto.getYaw(),
               proto.getRunway(),
               proto.getSpeed(),
               proto.getHold(),
               proto.getLift(),
               proto.getAirTicks(),
               proto.getMargin(),
               proto.isTight(),
               proto.isNarrow(),
               proto.isStops(),
               proto.lava,
               proto.drop,
               proto.getTurnAt(),
               proto.getTurn(),
               proto.getHops()
            );
            finalJumps.add(bound);
            // Ensure takeoff point has edge feature bit set
            PathPoint prevPt = rawArr[i - 1];
            rawArr[i - 1] = new PathPoint(
               prevPt.getBlock(),
               prevPt.getFeet(),
               prevPt.flags,
               prevPt.arrive,
               prevPt.features | FEATURE_EDGE
            );
         }
      }

      List<PathPoint> rawList = Arrays.asList(rawArr);
      float[] cumulativeTimes = WalkPathSmoother.computeCumulativeTimes(rawList, finalJumps, costs, world);
      List<PathPoint> smoothNodes = WalkPathSmoother.smoothPath(
         rawList,
         finalJumps,
         req.smooth(),
         req.smoothRules(),
         costs,
         req.avoid(),
         world
      );

      float totalCost = arena.gScore[goalNodeIdx];
      return new SearchModels.WalkSearchResult(
         SearchModels.STATUS_FOUND,
         totalCost,
         expanded,
         smoothNodes,
         new ArrayList<>(rawList),
         finalJumps,
         cumulativeTimes
      );
   }

   public static SurfaceInfo snapSurface(Vec3 pos, HyperlaneWorldState world) {
      SurfaceInfo direct = world.querySurfaceAtPoint(pos);
      if (direct != null) {
         return direct;
      }
      int bx = (int) Math.floor(pos.x);
      int by = (int) Math.floor(pos.y);
      int bz = (int) Math.floor(pos.z);
      int[] dyProbe = new int[]{0, -1, 1, -2, 2};
      for (int dy : dyProbe) {
         for (int[] off : SNAP_OFFSETS) {
            SurfaceInfo cand = world.querySurfaceAtBlock(bx + off[0], by + dy, bz + off[1]);
            if (cand != null) {
               return cand;
            }
         }
      }
      return null;
   }

   private record GoalSpec(long snappedPacked, Vec3 rawGoal, Vec3 snappedFeet, double acceptRadiusSq) {
   }

   private static List<GoalSpec> resolveGoals(List<Vec3> rawGoals, float radius, HyperlaneWorldState world) {
      List<GoalSpec> specs = new ArrayList<>(rawGoals.size());
      double effRad = Math.max(0.85, radius);
      double radSq = effRad * effRad;
      for (Vec3 g : rawGoals) {
         if (g == null) {
            continue;
         }
         SurfaceInfo surf = snapSurface(g, world);
         if (surf != null) {
            specs.add(new GoalSpec(surf.getBlock().asLong(), g, surf.getFeet(), radSq));
         } else {
            BlockPos fallback = BlockPos.containing(g);
            specs.add(new GoalSpec(fallback.asLong(), g, g, Math.max(1.25, radSq)));
         }
      }
      return specs;
   }

   private static boolean matchesAnyGoal(long curPacked, Vec3 curFeet, List<GoalSpec> goals) {
      for (int i = 0, n = goals.size(); i < n; i++) {
         GoalSpec g = goals.get(i);
         if (curPacked == g.snappedPacked) {
            return true;
         }
         double dx = curFeet.x - g.rawGoal.x;
         double dz = curFeet.z - g.rawGoal.z;
         double dy = Math.abs(curFeet.y - g.rawGoal.y);
         if (dx * dx + dz * dz <= g.acceptRadiusSq && dy <= 1.75) {
            return true;
         }
      }
      return false;
   }

   private static float computeHeuristic(Vec3 feet, List<GoalSpec> goals) {
      float best = Float.MAX_VALUE;
      for (int i = 0, n = goals.size(); i < n; i++) {
         Vec3 target = goals.get(i).snappedFeet;
         double dx = Math.abs(target.x - feet.x);
         double dz = Math.abs(target.z - feet.z);
         double dy = target.y - feet.y;
         // Octile horizontal distance + admissible vertical lower bound
         double diag = Math.min(dx, dz);
         double straight = Math.max(dx, dz) - diag;
         double h = diag * 1.41421356 + straight + (dy > 0.6 ? dy * 0.85 : Math.abs(dy) * 0.25);
         if ((float) h < best) {
            best = (float) h;
         }
      }
      return best == Float.MAX_VALUE ? 0.0F : best * 0.96F;
   }

   private static int derivePointFlags(SurfaceInfo surf, HyperlaneWorldState world) {
      int sFlags = surf.getFlags();
      HyperlaneBlockEntry entry = world.getBlockEntryAt(surf.getBlock());
      int flags = sFlags & 0xFFFF;
      if (entry.isLiquid()) {
         flags |= FLAG_LIQUID | FLAG_LIQUIDLIKE;
         if (entry.isWater()) {
            flags |= FLAG_WATER_SWIM;
         }
      }
      if (entry.isClimbable()) {
         flags |= FLAG_CLIMBABLE;
      }
      Vec3 feet = surf.getFeet();
      if (!world.isPassableBody(feet.x, feet.y + 0.02, feet.z, 0.6, 1.8)
         && world.isPassableBody(feet.x, feet.y + 0.02, feet.z, 0.6, 1.5)) {
         flags |= FLAG_SNEAK;
      }
      return flags;
   }

   private static int derivePointFlagsFromBlock(BlockPos pos, HyperlaneWorldState world) {
      HyperlaneBlockEntry entry = world.getBlockEntryAt(pos);
      int flags = 0;
      if (entry.isLiquid()) {
         flags |= FLAG_LIQUID | FLAG_LIQUIDLIKE;
         if (entry.isWater()) {
            flags |= FLAG_WATER_SWIM;
         }
      }
      if (entry.isClimbable()) {
         flags |= FLAG_CLIMBABLE;
      }
      return flags;
   }

   private static int classifyArriveKind(
      Vec3 fromFeet,
      Vec3 toFeet,
      int fromFlags,
      int toFlags,
      int rawEdgeKind,
      float stepHeight
   ) {
      if ((toFlags & (FLAG_LIQUID | FLAG_CLIMBABLE)) != 0 || (fromFlags & FLAG_CLIMBABLE) != 0) {
         return ARRIVE_SWIM_CLIMB;
      }
      double dy = toFeet.y - fromFeet.y;
      if (dy > stepHeight + 0.04) {
         return ARRIVE_JUMP;
      }
      if (dy > 0.06) {
         return ARRIVE_STEP;
      }
      if (dy < -0.65) {
         return ARRIVE_DROP;
      }
      return rawEdgeKind == 4 ? ARRIVE_PARKOUR : ARRIVE_WALK;
   }

   private static int deriveFeatures(int arrive, int toFlags) {
      int f = 0;
      if (arrive == ARRIVE_DROP || arrive == ARRIVE_PARKOUR) {
         f |= FEATURE_EDGE;
      }
      if ((toFlags & FLAG_SNEAK) != 0) {
         f |= FEATURE_SNEAK_SLOW;
      }
      return f;
   }

   private static float computeEdgeCost(
      int curIdx,
      NodeArena arena,
      Vec3 fromFeet,
      BlockPos toBlock,
      Vec3 toFeet,
      int toFlags,
      int arrive,
      List<SpatialRegion> avoidRegions,
      WalkTuning t,
      HyperlaneWorldState world
   ) {
      double dx = toFeet.x - fromFeet.x;
      double dz = toFeet.z - fromFeet.z;
      double dy = toFeet.y - fromFeet.y;
      float horizDist = (float) Math.hypot(dx, dz);
      float cost = Math.max(0.25F, horizDist);

      HyperlaneBlockEntry entry = world.getBlockEntryAt(toBlock);
      if (entry.isLava()) {
         cost += t.lava * 25.0F;
      }
      if (entry.isDamageHazard() || entry.isHazard()) {
         cost += t.hazard;
      }
      if (entry.speedFactor > 0.05F && entry.speedFactor < 0.99F) {
         cost /= entry.speedFactor;
      }

      boolean fromLiquid = (arena.flags[curIdx] & FLAG_LIQUID) != 0;
      boolean toLiquid = (toFlags & FLAG_LIQUID) != 0;
      if (toLiquid) {
         cost *= Math.max(1.0F, 1.0F / Math.max(0.18F, t.liquidStep));
         if (!fromLiquid) {
            cost += t.liquidTransition;
         }
      } else if (fromLiquid) {
         cost += t.liquidTransition * 0.5F;
      }

      if ((toFlags & FLAG_SNEAK) != 0) {
         cost *= 1.724138F;
      }

      switch (arrive) {
         case ARRIVE_STEP -> cost += t.step * (float) Math.max(0.25, dy);
         case ARRIVE_JUMP -> {
            cost += t.jump * 0.35F;
            if (arena.arrive[curIdx] == ARRIVE_JUMP) {
               cost += t.leapChain * 0.25F;
            }
         }
         case ARRIVE_DROP -> {
            float fall = (float) Math.max(0.0, -dy);
            cost += t.drop * 0.3F + Math.max(0.0F, fall - 1.0F) * (t.fall * 0.25F);
         }
         case ARRIVE_SWIM_CLIMB -> cost += (float) Math.abs(dy) * 1.35F;
         default -> {
         }
      }

      // Wall / ledge discomfort near solid walls or steep drop-offs
      if (t.wall > 0.01F && !toLiquid && (toFlags & FLAG_CLIMBABLE) == 0) {
         if (hasAdjacentWallOrLedge(toBlock, toFeet.y, world)) {
            cost += t.wall * 0.12F;
         }
      }

      // Soft penalty near exclusion regions within walk.area_reach
      if (avoidRegions != null && !avoidRegions.isEmpty() && t.area > 0.01F && t.areaReach > 0.05F) {
         for (int i = 0, n = avoidRegions.size(); i < n; i++) {
            double dist = SearchModels.distanceToRegion(avoidRegions.get(i), toFeet);
            if (dist < t.areaReach) {
               float ratio = (float) ((t.areaReach - dist) / t.areaReach);
               cost += t.area * ratio;
            }
         }
      }

      return cost;
   }

   private static boolean hasAdjacentWallOrLedge(BlockPos pos, double feetY, HyperlaneWorldState world) {
      int x = pos.getX();
      int y = (int) Math.floor(feetY);
      int z = pos.getZ();
      HyperlaneBlockEntry n = world.getBlockEntryAt(x, y + 1, z - 1);
      HyperlaneBlockEntry s = world.getBlockEntryAt(x, y + 1, z + 1);
      HyperlaneBlockEntry e = world.getBlockEntryAt(x + 1, y + 1, z);
      HyperlaneBlockEntry w = world.getBlockEntryAt(x - 1, y + 1, z);
      return !n.isAir() || !s.isAir() || !e.isAir() || !w.isAir();
   }

   private static Vec3 resolveApproachDir(int nodeIdx, NodeArena arena) {
      int p = arena.parent[nodeIdx];
      if (p < 0) {
         return null;
      }
      double dx = arena.feetX[nodeIdx] - arena.feetX[p];
      double dz = arena.feetZ[nodeIdx] - arena.feetZ[p];
      double len = Math.hypot(dx, dz);
      return len > 1.0E-4 ? new Vec3(dx / len, 0.0, dz / len) : null;
   }

   private record WalkTuning(
      float stepHeight,
      float liquidStep,
      float liquidTransition,
      boolean parkourEnabled,
      float wall,
      float step,
      float ledge,
      float jump,
      float leapChain,
      float drop,
      float fall,
      float area,
      float areaReach,
      float lava,
      float hazard
   ) {
      static WalkTuning fromWorld(HyperlaneWorldState w, WalkCosts c) {
         return new WalkTuning(
            c.stepHeight > 0.05F ? c.stepHeight : 0.6F,
            c.getLiquidStep() > 0.01F ? c.getLiquidStep() : 0.5F,
            c.getLiquidTransition() >= 0.0F ? c.getLiquidTransition() : 2.0F,
            c.isParkour() && w.getTuningFloat("parkour.enabled", 1.0F) > 0.5F,
            w.getTuningFloat("walk.wall", 1.5F),
            w.getTuningFloat("walk.step", 0.4F),
            w.getTuningFloat("walk.ledge", 1.0F),
            w.getTuningFloat("walk.jump", 6.0F),
            w.getTuningFloat("walk.leap_chain", 1.0F),
            w.getTuningFloat("walk.drop", 2.0F),
            w.getTuningFloat("walk.fall", 4.0F),
            w.getTuningFloat("walk.area", 4.0F),
            w.getTuningFloat("walk.area_reach", 1.5F),
            w.getTuningFloat("walk.lava", 1.0F),
            w.getTuningFloat("walk.hazard", 20.0F)
         );
      }
   }

   private static final class NodeArena {
      long[] packedPos;
      int[] bx;
      int[] by;
      int[] bz;
      double[] feetX;
      double[] feetY;
      double[] feetZ;
      float[] gScore;
      float[] fScore;
      int[] parent;
      int[] arrive;
      int[] flags;
      int[] features;
      int[] jumpIdx;
      boolean[] closed;
      int size;

      NodeArena(int cap) {
         this.packedPos = new long[cap];
         this.bx = new int[cap];
         this.by = new int[cap];
         this.bz = new int[cap];
         this.feetX = new double[cap];
         this.feetY = new double[cap];
         this.feetZ = new double[cap];
         this.gScore = new float[cap];
         this.fScore = new float[cap];
         this.parent = new int[cap];
         this.arrive = new int[cap];
         this.flags = new int[cap];
         this.features = new int[cap];
         this.jumpIdx = new int[cap];
         this.closed = new boolean[cap];
      }

      int allocate(
         long packed,
         int x,
         int y,
         int z,
         Vec3 feet,
         float g,
         float f,
         int parentIdx,
         int arriveKind,
         int ptFlags,
         int ptFeatures,
         int jumpRecIdx
      ) {
         int idx = this.size;
         if (idx == this.packedPos.length) {
            int nextCap = idx * 2;
            this.packedPos = Arrays.copyOf(this.packedPos, nextCap);
            this.bx = Arrays.copyOf(this.bx, nextCap);
            this.by = Arrays.copyOf(this.by, nextCap);
            this.bz = Arrays.copyOf(this.bz, nextCap);
            this.feetX = Arrays.copyOf(this.feetX, nextCap);
            this.feetY = Arrays.copyOf(this.feetY, nextCap);
            this.feetZ = Arrays.copyOf(this.feetZ, nextCap);
            this.gScore = Arrays.copyOf(this.gScore, nextCap);
            this.fScore = Arrays.copyOf(this.fScore, nextCap);
            this.parent = Arrays.copyOf(this.parent, nextCap);
            this.arrive = Arrays.copyOf(this.arrive, nextCap);
            this.flags = Arrays.copyOf(this.flags, nextCap);
            this.features = Arrays.copyOf(this.features, nextCap);
            this.jumpIdx = Arrays.copyOf(this.jumpIdx, nextCap);
            this.closed = Arrays.copyOf(this.closed, nextCap);
         }
         this.packedPos[idx] = packed;
         this.bx[idx] = x;
         this.by[idx] = y;
         this.bz[idx] = z;
         this.feetX[idx] = feet.x;
         this.feetY[idx] = feet.y;
         this.feetZ[idx] = feet.z;
         this.gScore[idx] = g;
         this.fScore[idx] = f;
         this.parent[idx] = parentIdx;
         this.arrive[idx] = arriveKind;
         this.flags[idx] = ptFlags;
         this.features[idx] = ptFeatures;
         this.jumpIdx[idx] = jumpRecIdx;
         this.closed[idx] = false;
         this.size = idx + 1;
         return idx;
      }
   }

   private static final class OpenMinHeap {
      private int[] nodes;
      private float[] priorities;
      private int size;

      OpenMinHeap(int initialCap) {
         this.nodes = new int[initialCap];
         this.priorities = new float[initialCap];
      }

      boolean isEmpty() {
         return this.size == 0;
      }

      void push(int nodeIdx, float fScore) {
         if (this.size == this.nodes.length) {
            int nextCap = this.size * 2;
            this.nodes = Arrays.copyOf(this.nodes, nextCap);
            this.priorities = Arrays.copyOf(this.priorities, nextCap);
         }
         int i = this.size++;
         while (i > 0) {
            int p = (i - 1) >>> 1;
            if (this.priorities[p] <= fScore) {
               break;
            }
            this.nodes[i] = this.nodes[p];
            this.priorities[i] = this.priorities[p];
            i = p;
         }
         this.nodes[i] = nodeIdx;
         this.priorities[i] = fScore;
      }

      int popMin() {
         int minNode = this.nodes[0];
         int last = --this.size;
         if (last > 0) {
            int movedNode = this.nodes[last];
            float movedPrio = this.priorities[last];
            int i = 0;
            int half = this.size >>> 1;
            while (i < half) {
               int left = (i << 1) + 1;
               int right = left + 1;
               int bestChild = left;
               float bestPrio = this.priorities[left];
               if (right < this.size && this.priorities[right] < bestPrio) {
                  bestChild = right;
                  bestPrio = this.priorities[right];
               }
               if (movedPrio <= bestPrio) {
                  break;
               }
               this.nodes[i] = this.nodes[bestChild];
               this.priorities[i] = bestPrio;
               i = bestChild;
            }
            this.nodes[i] = movedNode;
            this.priorities[i] = movedPrio;
         }
         return minNode;
      }
   }

   private static final class LongIntMap {
      private long[] keys;
      private int[] vals;
      private boolean[] used;
      private int mask;
      private int count;
      private int resizeAt;

      LongIntMap(int capacityPow2) {
         int cap = Integer.highestOneBit(Math.max(16, capacityPow2 - 1)) << 1;
         this.keys = new long[cap];
         this.vals = new int[cap];
         this.used = new boolean[cap];
         this.mask = cap - 1;
         this.resizeAt = (cap * 3) >>> 2;
      }

      int get(long key) {
         int idx = mix(key) & this.mask;
         while (this.used[idx]) {
            if (this.keys[idx] == key) {
               return this.vals[idx];
            }
            idx = (idx + 1) & this.mask;
         }
         return -1;
      }

      void put(long key, int val) {
         if (this.count >= this.resizeAt) {
            this.rehash();
         }
         int idx = mix(key) & this.mask;
         while (this.used[idx]) {
            if (this.keys[idx] == key) {
               this.vals[idx] = val;
               return;
            }
            idx = (idx + 1) & this.mask;
         }
         this.used[idx] = true;
         this.keys[idx] = key;
         this.vals[idx] = val;
         this.count++;
      }

      private void rehash() {
         int newCap = this.keys.length << 1;
         long[] oldKeys = this.keys;
         int[] oldVals = this.vals;
         boolean[] oldUsed = this.used;
         this.keys = new long[newCap];
         this.vals = new int[newCap];
         this.used = new boolean[newCap];
         this.mask = newCap - 1;
         this.resizeAt = (newCap * 3) >>> 2;
         this.count = 0;
         for (int i = 0; i < oldUsed.length; i++) {
            if (oldUsed[i]) {
               this.put(oldKeys[i], oldVals[i]);
            }
         }
      }

      private static int mix(long z) {
         z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
         z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
         return (int) (z ^ (z >>> 31));
      }
   }
}
