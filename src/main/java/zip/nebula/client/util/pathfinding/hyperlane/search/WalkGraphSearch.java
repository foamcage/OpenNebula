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
import zip.nebula.client.util.pathfinding.hyperlane.search.WalkSearchStructures.GoalSpec;
import zip.nebula.client.util.pathfinding.hyperlane.search.WalkSearchStructures.LongIntMap;
import zip.nebula.client.util.pathfinding.hyperlane.search.WalkSearchStructures.NodeArena;
import zip.nebula.client.util.pathfinding.hyperlane.search.WalkSearchStructures.OpenMinHeap;
import zip.nebula.client.util.pathfinding.hyperlane.search.WalkSearchStructures.WalkTuning;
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

    private static final class SearchContext {
        final SearchModels.WalkSearchRequest req;
        final Set<Long> avoidBlockSet;
        final List<GoalSpec> goalSpecs;
        final WalkCosts costs;
        final WalkTuning tuning;
        final NodeArena arena = new NodeArena(1024);
        final OpenMinHeap openHeap = new OpenMinHeap(1024);
        final LongIntMap nodeByPos = new LongIntMap(2048);
        final List<ParkourJump> recordedJumps = new ArrayList<>();
        final HyperlaneWorldState world;

        SearchContext(
            SearchModels.WalkSearchRequest req,
            Set<Long> avoidBlockSet,
            List<GoalSpec> goalSpecs,
            WalkCosts costs,
            HyperlaneWorldState world
        ) {
            this.req = req;
            this.avoidBlockSet = avoidBlockSet != null ? avoidBlockSet : Collections.emptySet();
            this.goalSpecs = goalSpecs;
            this.costs = costs;
            this.tuning = WalkTuning.fromWorld(world, costs);
            this.world = world;
        }
    }

    private WalkGraphSearch() {
    }

    public static byte[] executeOpcode9(byte[] payload, HyperlaneWorldState world) {
        if (payload == null || world == null) {
            return SearchBinaryCodec.NOT_READY_BYTES;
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
        List<GoalSpec> goalSpecs = startSurf != null ? resolveGoals(req.goals(), req.radius(), world) : List.of();
        if (startSurf == null || goalSpecs.isEmpty()) {
            return SearchModels.WalkSearchResult.empty(SearchModels.STATUS_EXHAUSTED, session.getExpandedCount());
        }

        WalkCosts costs = resolveActiveWalkCosts(req, world);
        SearchContext ctx = new SearchContext(req, extraAvoidPacked, goalSpecs, costs, world);
        seedStartNode(ctx, startSurf);
        return executeSearchLoop(ctx, session);
    }

    private static WalkCosts resolveActiveWalkCosts(SearchModels.WalkSearchRequest req, HyperlaneWorldState world) {
        WalkCosts costs = req.costs() != null ? req.costs() : world.getMovementProfile();
        return costs != null ? costs : new WalkCosts();
    }

    private static void seedStartNode(SearchContext ctx, SurfaceInfo startSurf) {
        BlockPos startBlock = startSurf.getBlock();
        long startKey = startBlock.asLong();
        int startFlags = derivePointFlags(startSurf, ctx.world);
        float h0 = computeHeuristic(startSurf.getFeet(), ctx.goalSpecs);
        int startIdx = ctx.arena.allocate(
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
        ctx.nodeByPos.put(startKey, startIdx);
        ctx.openHeap.push(startIdx, h0);
    }

    private static SearchModels.WalkSearchResult executeSearchLoop(
        SearchContext ctx,
        SearchProgressTracker.SearchSession session
    ) {
        while (!ctx.openHeap.isEmpty()) {
            int curIdx = ctx.openHeap.popMin();
            if (ctx.arena.closed[curIdx]) {
                continue;
            }
            ctx.arena.closed[curIdx] = true;

            Vec3 curFeet = new Vec3(ctx.arena.feetX[curIdx], ctx.arena.feetY[curIdx], ctx.arena.feetZ[curIdx]);
            if (matchesAnyGoal(ctx.arena.packedPos[curIdx], curFeet, ctx.goalSpecs)) {
                return reconstructFoundResult(curIdx, ctx, session.getExpandedCount());
            }

            int stepStatus = session.stepExpansion();
            if (stepStatus != SearchModels.STATUS_FOUND) {
                return SearchModels.WalkSearchResult.empty(stepStatus, session.getExpandedCount());
            }

            BlockPos curBlock = new BlockPos(ctx.arena.bx[curIdx], ctx.arena.by[curIdx], ctx.arena.bz[curIdx]);
            Set<Long> visitedDirect = expandDirectWalkEdges(ctx, curIdx, curBlock, curFeet);
            if ((ctx.arena.flags[curIdx] & (FLAG_LIQUID | FLAG_CLIMBABLE)) != 0) {
                expandVerticalColumn(ctx, curIdx, curBlock, visitedDirect);
            }
            if (ctx.tuning.parkourEnabled() && (ctx.arena.flags[curIdx] & (FLAG_LIQUID | FLAG_CLIMBABLE)) == 0) {
                expandParkourNeighbors(ctx, curIdx, curBlock, curFeet, visitedDirect);
            }
        }
        return SearchModels.WalkSearchResult.empty(SearchModels.STATUS_EXHAUSTED, session.getExpandedCount());
    }

    private static Set<Long> expandDirectWalkEdges(
        SearchContext ctx,
        int curIdx,
        BlockPos curBlock,
        Vec3 curFeet
    ) {
        List<NativePathfinderBridge.EdgeInfo> edges = ctx.world.getWalkGraphEdges(curBlock, ctx.costs);
        Set<Long> visited = edges.isEmpty() ? Collections.emptySet() : new HashSet<>(edges.size() * 2);
        float curG = ctx.arena.gScore[curIdx];

        for (int i = 0, n = edges.size(); i < n; i++) {
            NativePathfinderBridge.EdgeInfo edge = edges.get(i);
            BlockPos toBlock = edge.getTo();
            long toKey = toBlock.asLong();
            visited.add(toKey);
            if (ctx.avoidBlockSet.contains(toKey)) {
                continue;
            }
            int existing = ctx.nodeByPos.get(toKey);
            if (existing >= 0 && ctx.arena.closed[existing]) {
                continue;
            }

            SurfaceInfo toSurf = ctx.world.querySurfaceAtBlock(toBlock);
            Vec3 toFeet = toSurf != null
                ? toSurf.getFeet()
                : new Vec3(toBlock.getX() + 0.5, curFeet.y + edge.getRise(), toBlock.getZ() + 0.5);
            if (SearchModels.isExcludedPoint(ctx.req.avoid(), toFeet)) {
                continue;
            }

            int toFlags = toSurf != null ? derivePointFlags(toSurf, ctx.world) : derivePointFlagsFromBlock(toBlock, ctx.world);
            int arrive = classifyArriveKind(curFeet, toFeet, ctx.arena.flags[curIdx], toFlags, edge.getKind(), ctx.tuning.stepHeight());
            float stepCost = computeEdgeCost(curIdx, ctx.arena, curFeet, toBlock, toFeet, toFlags, arrive, ctx.req.avoid(), ctx.tuning, ctx.world);
            if (Float.isFinite(stepCost)) {
                relaxNeighbor(ctx, curIdx, curG + stepCost, toKey, toBlock, toFeet, arrive, toFlags, deriveFeatures(arrive, toFlags), -1);
            }
        }
        return visited;
    }

    private static void expandVerticalColumn(
        SearchContext ctx,
        int curIdx,
        BlockPos curBlock,
        Set<Long> visitedDirect
    ) {
        float curG = ctx.arena.gScore[curIdx];
        int[] dys = new int[]{1, -1};
        for (int dy : dys) {
            BlockPos nextPos = curBlock.offset(0, dy, 0);
            long key = nextPos.asLong();
            if (visitedDirect.contains(key) || ctx.avoidBlockSet.contains(key)) {
                continue;
            }
            HyperlaneBlockEntry entry = ctx.world.getBlockEntryAt(nextPos);
            if (!entry.isWater() && !entry.isClimbable() && !entry.isBubbleUp() && !entry.isBubbleDown()) {
                continue;
            }
            Vec3 nextFeet = new Vec3(nextPos.getX() + 0.5, nextPos.getY(), nextPos.getZ() + 0.5);
            if (!ctx.world.isPassableBody(nextFeet.x, nextFeet.y + 0.02, nextFeet.z, 0.6, 1.8)
                || SearchModels.isExcludedPoint(ctx.req.avoid(), nextFeet)) {
                continue;
            }
            int flags = derivePointFlagsFromBlock(nextPos, ctx.world);
            float cost = entry.isClimbable() ? 1.85F : Math.max(1.1F, 1.4F / Math.max(0.2F, ctx.tuning.liquidStep()));
            relaxNeighbor(ctx, curIdx, curG + cost, key, nextPos, nextFeet, ARRIVE_SWIM_CLIMB, flags, 0, -1);
        }
    }

    private static void expandParkourNeighbors(
        SearchContext ctx,
        int curIdx,
        BlockPos curBlock,
        Vec3 curFeet,
        Set<Long> visitedDirect
    ) {
        Vec3 approachDir = resolveApproachDir(curIdx, ctx.arena);
        List<ParkourSimulator.EvaluatedJump> jumps = ParkourSimulator.expandParkourJumps(
            curBlock,
            curFeet,
            approachDir,
            ctx.costs,
            ctx.req.avoid(),
            ctx.world
        );
        float curG = ctx.arena.gScore[curIdx];
        for (int j = 0, jn = jumps.size(); j < jn; j++) {
            ParkourSimulator.EvaluatedJump ej = jumps.get(j);
            BlockPos landBlock = ej.landingBlock();
            long landKey = landBlock.asLong();
            if (visitedDirect.contains(landKey) || ctx.avoidBlockSet.contains(landKey)) {
                continue;
            }
            int existing = ctx.nodeByPos.get(landKey);
            if (existing >= 0 && ctx.arena.closed[existing]) {
                continue;
            }
            int landFlags = derivePointFlags(ej.landingSurface(), ctx.world);
            int jumpRecIdx = ctx.recordedJumps.size();
            ctx.recordedJumps.add(ej.jump());
            relaxNeighbor(
                ctx,
                curIdx,
                curG + ej.totalCost(),
                landKey,
                landBlock,
                ej.jump().getLandingFeet(),
                ARRIVE_PARKOUR,
                landFlags,
                FEATURE_EDGE,
                jumpRecIdx
            );
        }
    }

    private static void relaxNeighbor(
        SearchContext ctx,
        int parentIdx,
        float tentativeG,
        long toKey,
        BlockPos toBlock,
        Vec3 toFeet,
        int arrive,
        int flags,
        int features,
        int jumpRecIdx
    ) {
        int existing = ctx.nodeByPos.get(toKey);
        if (existing < 0) {
            float f = tentativeG + computeHeuristic(toFeet, ctx.goalSpecs);
            int newIdx = ctx.arena.allocate(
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
            ctx.nodeByPos.put(toKey, newIdx);
            ctx.openHeap.push(newIdx, f);
            return;
        }
        if (!ctx.arena.closed[existing] && tentativeG + 1.0E-5F < ctx.arena.gScore[existing]) {
            float h = ctx.arena.fScore[existing] - ctx.arena.gScore[existing];
            float newF = tentativeG + h;
            ctx.arena.gScore[existing] = tentativeG;
            ctx.arena.fScore[existing] = newF;
            ctx.arena.parent[existing] = parentIdx;
            ctx.arena.arrive[existing] = arrive;
            ctx.arena.flags[existing] = flags;
            ctx.arena.features[existing] = features;
            ctx.arena.feetX[existing] = toFeet.x;
            ctx.arena.feetY[existing] = toFeet.y;
            ctx.arena.feetZ[existing] = toFeet.z;
            ctx.arena.jumpIdx[existing] = jumpRecIdx;
            ctx.openHeap.push(existing, newF);
        }
    }

    private static SearchModels.WalkSearchResult reconstructFoundResult(
        int goalNodeIdx,
        SearchContext ctx,
        int expanded
    ) {
        int chainLen = 0;
        for (int cur = goalNodeIdx; cur >= 0; cur = ctx.arena.parent[cur]) {
            chainLen++;
        }

        PathPoint[] rawArr = new PathPoint[chainLen];
        int[] nodeChain = new int[chainLen];
        int writePos = chainLen - 1;
        for (int cur = goalNodeIdx; cur >= 0; cur = ctx.arena.parent[cur]) {
            nodeChain[writePos] = cur;
            BlockPos bp = new BlockPos(ctx.arena.bx[cur], ctx.arena.by[cur], ctx.arena.bz[cur]);
            Vec3 feet = new Vec3(ctx.arena.feetX[cur], ctx.arena.feetY[cur], ctx.arena.feetZ[cur]);
            rawArr[writePos] = new PathPoint(bp, feet, ctx.arena.flags[cur], ctx.arena.arrive[cur], ctx.arena.features[cur]);
            writePos--;
        }

        List<ParkourJump> finalJumps = bindRecordedJumps(ctx.arena, nodeChain, rawArr, ctx.recordedJumps);
        List<PathPoint> rawList = Arrays.asList(rawArr);
        float[] cumulativeTimes = WalkPathSmoother.computeCumulativeTimes(rawList, finalJumps, ctx.costs, ctx.world);
        List<PathPoint> smoothNodes = WalkPathSmoother.smoothPath(
            rawList,
            finalJumps,
            ctx.req.smooth(),
            ctx.req.smoothRules(),
            ctx.costs,
            ctx.req.avoid(),
            ctx.world
        );

        return new SearchModels.WalkSearchResult(
            SearchModels.STATUS_FOUND,
            ctx.arena.gScore[goalNodeIdx],
            expanded,
            smoothNodes,
            new ArrayList<>(rawList),
            finalJumps,
            cumulativeTimes
        );
    }

    private static List<ParkourJump> bindRecordedJumps(
        NodeArena arena,
        int[] nodeChain,
        PathPoint[] rawArr,
        List<ParkourJump> recordedJumps
    ) {
        List<ParkourJump> finalJumps = new ArrayList<>();
        for (int i = 1; i < nodeChain.length; i++) {
            int jRec = arena.jumpIdx[nodeChain[i]];
            if (jRec < 0 || jRec >= recordedJumps.size()) {
                continue;
            }
            ParkourJump proto = recordedJumps.get(jRec);
            finalJumps.add(new ParkourJump(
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
            ));
            PathPoint prevPt = rawArr[i - 1];
            rawArr[i - 1] = new PathPoint(
                prevPt.getBlock(),
                prevPt.getFeet(),
                prevPt.flags,
                prevPt.arrive,
                prevPt.features | FEATURE_EDGE
            );
        }
        return finalJumps;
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
            if (curPacked == g.snappedPacked()) {
                return true;
            }
            double dx = curFeet.x - g.rawGoal().x;
            double dz = curFeet.z - g.rawGoal().z;
            double dy = Math.abs(curFeet.y - g.rawGoal().y);
            if (dx * dx + dz * dz <= g.acceptRadiusSq() && dy <= 1.75) {
                return true;
            }
        }
        return false;
    }

    private static float computeHeuristic(Vec3 feet, List<GoalSpec> goals) {
        float best = Float.MAX_VALUE;
        for (int i = 0, n = goals.size(); i < n; i++) {
            Vec3 target = goals.get(i).snappedFeet();
            double dx = Math.abs(target.x - feet.x);
            double dz = Math.abs(target.z - feet.z);
            double dy = target.y - feet.y;
            double diag = Math.min(dx, dz);
            double straight = Math.max(dx, dz) - diag;
            double vert = dy > 0.6 ? dy * 0.85 : Math.abs(dy) * 0.25;
            float h = (float) (diag * 1.41421356 + straight + vert);
            if (h < best) {
                best = h;
            }
        }
        return best == Float.MAX_VALUE ? 0.0F : best * 0.96F;
    }

    private static int derivePointFlags(SurfaceInfo surf, HyperlaneWorldState world) {
        HyperlaneBlockEntry entry = world.getBlockEntryAt(surf.getBlock());
        int flags = surf.getFlags() & 0xFFFF;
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
        double dy = toFeet.y - fromFeet.y;
        float cost = Math.max(0.25F, (float) Math.hypot(toFeet.x - fromFeet.x, toFeet.z - fromFeet.z));

        HyperlaneBlockEntry entry = world.getBlockEntryAt(toBlock);
        if (entry.isLava()) {
            cost += t.lava() * 25.0F;
        }
        if (entry.isDamageHazard() || entry.isHazard()) {
            cost += t.hazard();
        }
        if (entry.speedFactor > 0.05F && entry.speedFactor < 0.99F) {
            cost /= entry.speedFactor;
        }

        boolean fromLiquid = (arena.flags[curIdx] & FLAG_LIQUID) != 0;
        boolean toLiquid = (toFlags & FLAG_LIQUID) != 0;
        if (toLiquid) {
            cost *= Math.max(1.0F, 1.0F / Math.max(0.18F, t.liquidStep()));
            if (!fromLiquid) {
                cost += t.liquidTransition();
            }
        } else if (fromLiquid) {
            cost += t.liquidTransition() * 0.5F;
        }
        if ((toFlags & FLAG_SNEAK) != 0) {
            cost = cost * 4.0F + 18.0F;
        }

        cost += computeArriveExtraCost(curIdx, arena, arrive, dy, t);
        return cost + computeWallAndAreaPenalty(toBlock, toFeet, toFlags, toLiquid, arrive, avoidRegions, t, world);
    }

    private static float computeArriveExtraCost(int curIdx, NodeArena arena, int arrive, double dy, WalkTuning t) {
        return switch (arrive) {
            case ARRIVE_STEP -> t.step() * (float) Math.max(0.25, dy);
            case ARRIVE_JUMP -> t.jump() * 0.35F + (arena.arrive[curIdx] == ARRIVE_JUMP ? t.leapChain() * 0.25F : 0.0F);
            case ARRIVE_DROP -> {
                float fall = (float) Math.max(0.0, -dy);
                yield t.drop() * 0.3F + Math.max(0.0F, fall - 1.0F) * (t.fall() * 0.25F);
            }
            case ARRIVE_SWIM_CLIMB -> (float) Math.abs(dy) * 1.35F;
            default -> 0.0F;
        };
    }

    private static float computeWallAndAreaPenalty(
        BlockPos toBlock,
        Vec3 toFeet,
        int toFlags,
        boolean toLiquid,
        int arrive,
        List<SpatialRegion> avoidRegions,
        WalkTuning t,
        HyperlaneWorldState world
    ) {
        float penalty = 0.0F;
        if (!toLiquid && (toFlags & FLAG_CLIMBABLE) == 0) {
            if (isNarrowPinchCorridor(toBlock, toFeet.y, world)) {
                boolean hasLowOverhead = isSolidObstacle(world.getBlockEntryAt(toBlock.getX(), (int) Math.floor(toFeet.y) + 2, toBlock.getZ()));
                penalty += (arrive != ARRIVE_WALK || hasLowOverhead) ? 10.0F : 6.0F;
            } else if (t.wall() > 0.01F && hasAdjacentWallOrLedge(toBlock, toFeet.y, world)) {
                penalty += t.wall() * 0.12F;
            }
        }
        if (avoidRegions != null && !avoidRegions.isEmpty() && t.area() > 0.01F && t.areaReach() > 0.05F) {
            for (int i = 0, n = avoidRegions.size(); i < n; i++) {
                double dist = SearchModels.distanceToRegion(avoidRegions.get(i), toFeet);
                if (dist < t.areaReach()) {
                    penalty += t.area() * (float) ((t.areaReach() - dist) / t.areaReach());
                }
            }
        }
        return penalty;
    }

    private static boolean isSolidObstacle(HyperlaneBlockEntry entry) {
        return entry != null && !entry.isAir() && !entry.isLiquid() && !entry.collisionBoxes.isEmpty();
    }

    private static boolean isNarrowPinchCorridor(BlockPos pos, double feetY, HyperlaneWorldState world) {
        int x = pos.getX();
        int y = (int) Math.floor(feetY);
        int z = pos.getZ();
        boolean blockWest = isSolidObstacle(world.getBlockEntryAt(x - 1, y, z))
            || isSolidObstacle(world.getBlockEntryAt(x - 1, y + 1, z));
        boolean blockEast = isSolidObstacle(world.getBlockEntryAt(x + 1, y, z))
            || isSolidObstacle(world.getBlockEntryAt(x + 1, y + 1, z));
        if (blockWest && blockEast) {
            return true;
        }
        boolean blockNorth = isSolidObstacle(world.getBlockEntryAt(x, y, z - 1))
            || isSolidObstacle(world.getBlockEntryAt(x, y + 1, z - 1));
        boolean blockSouth = isSolidObstacle(world.getBlockEntryAt(x, y, z + 1))
            || isSolidObstacle(world.getBlockEntryAt(x, y + 1, z + 1));
        return blockNorth && blockSouth;
    }

    private static boolean hasAdjacentWallOrLedge(BlockPos pos, double feetY, HyperlaneWorldState world) {
        int x = pos.getX();
        int y = (int) Math.floor(feetY);
        int z = pos.getZ();
        return !world.getBlockEntryAt(x, y + 1, z - 1).isAir()
            || !world.getBlockEntryAt(x, y + 1, z + 1).isAir()
            || !world.getBlockEntryAt(x + 1, y + 1, z).isAir()
            || !world.getBlockEntryAt(x - 1, y + 1, z).isAir();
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
}
