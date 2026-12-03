package zip.nebula.client.util.pathfinding.hyperlane.world;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;

public final class HyperlaneLineEvaluator {
    private static final double LINE_WALK_HALF_WIDTH = 0.35;
    private static final double PLAYER_HALF_WIDTH = 0.3;
    private static final double PLAYER_HEIGHT = 1.8;
    private static final double BIG_Y_THRESHOLD = 1.75;
    private static final double EPS = 1.0E-4;
    private static final int LIQUID_FLAGS = HyperlaneSurfaceEvaluator.SURF_WATER | HyperlaneSurfaceEvaluator.SURF_LAVA;

    private record LineWalkPricing(
        double maxJump,
        double stepHeight,
        double leapExtra,
        double liquidStep,
        double liquidTransition,
        float jumpTuning,
        float dropTuning,
        float fallTuning,
        float sneakSpeed,
        float hazardTuning,
        float lavaTuning
    ) {
        static LineWalkPricing resolve(HyperlaneWorldState world, WalkCosts costs) {
            WalkCosts active = costs != null ? costs : world.getMovementProfile();
            return new LineWalkPricing(
                active != null ? Math.max(1.25, active.getJumpHeight()) : 1.25,
                active != null ? Math.max(0.6, active.stepHeight) : 0.6,
                active != null ? active.getLeap() : 0.0,
                active != null ? active.getLiquidStep() : 3.5,
                active != null ? active.getLiquidTransition() : 1.0,
                world.getTuningFloat("walk.jump", 6.0F),
                world.getTuningFloat("walk.drop", 2.0F),
                world.getTuningFloat("walk.fall", 4.0F),
                Math.max(0.05F, world.getTuningFloat("walk.sneak_speed", 0.23F)),
                world.getTuningFloat("walk.hazard", 20.0F),
                world.getTuningFloat("walk.lava", 1.0F)
            );
        }
    }

    private HyperlaneLineEvaluator() {
    }

    public static NativePathfinderBridge.LineCheck checkDirectLine(
        HyperlaneWorldState world,
        Vec3 from,
        Vec3 to
    ) {
        if (from == null || to == null) {
            return new NativePathfinderBridge.LineCheck(false, true, false);
        }
        SurfaceInfo startSurf = world.querySurfaceAtPoint(from);
        SurfaceInfo endSurf = world.querySurfaceAtPoint(to);
        if (startSurf == null || endSurf == null) {
            return new NativePathfinderBridge.LineCheck(false, true, false);
        }

        boolean bigY = Math.abs(endSurf.getTop() - startSurf.getTop()) > BIG_Y_THRESHOLD;
        double dx = to.x - from.x;
        double dz = to.z - from.z;
        int steps = Math.max(1, (int) Math.ceil(Math.hypot(dx, dz) * 3.0));
        if (steps > 4096) {
            return new NativePathfinderBridge.LineCheck(false, bigY, false);
        }
        return stepDirectLineCheck(world, from, dx, dz, steps, startSurf, endSurf, bigY);
    }

    private static NativePathfinderBridge.LineCheck stepDirectLineCheck(
        HyperlaneWorldState world,
        Vec3 from,
        double dx,
        double dz,
        int steps,
        SurfaceInfo startSurf,
        SurfaceInfo endSurf,
        boolean bigY
    ) {
        WalkCosts profile = world.getMovementProfile();
        double maxJump = profile != null ? Math.max(1.25, profile.getJumpHeight()) : 1.25;
        boolean hasLiquid = ((startSurf.getFlags() | endSurf.getFlags()) & LIQUID_FLAGS) != 0;
        double prevTop = startSurf.getTop();

        for (int i = 1; i <= steps; i++) {
            double t = (double) i / (double) steps;
            double sx = from.x + dx * t;
            double sz = from.z + dz * t;
            SurfaceInfo curSurf = world.querySurfaceAtPoint(sx, prevTop, sz);
            if (curSurf == null) {
                return new NativePathfinderBridge.LineCheck(false, bigY, hasLiquid);
            }
            double rise = curSurf.getTop() - prevTop;
            if (rise > maxJump + 0.0625 || rise < -3.25) {
                return new NativePathfinderBridge.LineCheck(false, bigY, hasLiquid);
            }
            double highTop = Math.max(prevTop, curSurf.getTop());
            if ((curSurf.getFlags() & HyperlaneSurfaceEvaluator.SURF_SNEAK_ONLY) != 0) {
                return new NativePathfinderBridge.LineCheck(false, bigY, hasLiquid);
            }
            if (!world.isPassableBody(sx, highTop + EPS, sz, LINE_WALK_HALF_WIDTH * 2.0, PLAYER_HEIGHT - EPS)) {
                return new NativePathfinderBridge.LineCheck(false, bigY, hasLiquid);
            }
            if ((curSurf.getFlags() & LIQUID_FLAGS) != 0) {
                hasLiquid = true;
            }
            prevTop = curSurf.getTop();
        }

        boolean reachesEnd = Math.abs(prevTop - endSurf.getTop()) <= 1.25;
        return new NativePathfinderBridge.LineCheck(reachesEnd, bigY, hasLiquid);
    }

    public static Double measureLineWalkCost(
        HyperlaneWorldState world,
        Vec3 from,
        Vec3 to,
        WalkCosts costs
    ) {
        if (from == null || to == null) {
            return null;
        }
        SurfaceInfo startSurf = world.querySurfaceAtPoint(from);
        SurfaceInfo endSurf = world.querySurfaceAtPoint(to);
        if (startSurf == null || endSurf == null) {
            return null;
        }

        LineWalkPricing pricing = LineWalkPricing.resolve(world, costs);
        double dx = to.x - from.x;
        double dz = to.z - from.z;
        double horizDist = Math.hypot(dx, dz);
        if (horizDist < 1.0E-5) {
            return Math.abs(endSurf.getTop() - startSurf.getTop()) <= pricing.maxJump() ? 0.0 : null;
        }

        int steps = Math.max(1, (int) Math.ceil(horizDist * 3.0));
        if (steps > 4096) {
            return null;
        }

        double stepLen = horizDist / steps;
        double totalCost = 0.0;
        SurfaceInfo prev = startSurf;
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / (double) steps;
            double sx = from.x + dx * t;
            double sz = from.z + dz * t;
            SurfaceInfo cur = world.querySurfaceAtPoint(sx, prev.getTop(), sz);
            double segCost = evaluateWalkLineStep(world, sx, sz, prev, cur, stepLen, pricing);
            if (!Double.isFinite(segCost)) {
                return null;
            }
            totalCost += segCost;
            prev = cur;
        }
        return Math.abs(prev.getTop() - endSurf.getTop()) <= 1.25 ? totalCost : null;
    }

    private static double evaluateWalkLineStep(
        HyperlaneWorldState world,
        double sx,
        double sz,
        SurfaceInfo prev,
        SurfaceInfo cur,
        double stepLen,
        LineWalkPricing p
    ) {
        if (cur == null) {
            return Double.NaN;
        }
        double rise = cur.getTop() - prev.getTop();
        if (rise > p.maxJump() + 0.0625 || rise < -8.0) {
            return Double.NaN;
        }
        double highTop = Math.max(prev.getTop(), cur.getTop());
        boolean sneak = ((prev.getFlags() | cur.getFlags()) & HyperlaneSurfaceEvaluator.SURF_SNEAK_ONLY) != 0;
        double reqH = sneak && Math.abs(rise) <= p.stepHeight() ? 1.5 : PLAYER_HEIGHT;
        if (!world.isPassableBody(sx, highTop + EPS, sz, PLAYER_HALF_WIDTH * 2.0, reqH - EPS)) {
            return Double.NaN;
        }

        boolean curWater = (cur.getFlags() & HyperlaneSurfaceEvaluator.SURF_WATER) != 0;
        boolean prevWater = (prev.getFlags() & HyperlaneSurfaceEvaluator.SURF_WATER) != 0;
        boolean curLava = (cur.getFlags() & HyperlaneSurfaceEvaluator.SURF_LAVA) != 0;

        double segCost = baseLineStepCost(stepLen, sneak, curLava, curWater, p);
        if (curWater != prevWater) {
            segCost += p.liquidTransition();
        }
        if (!cur.getBlock().equals(prev.getBlock())) {
            segCost += blockTransitionExtraCost(cur, rise, curLava, p);
        }
        return segCost;
    }

    private static double baseLineStepCost(
        double stepLen,
        boolean sneak,
        boolean curLava,
        boolean curWater,
        LineWalkPricing p
    ) {
        if (sneak) {
            return stepLen / p.sneakSpeed();
        }
        if (curLava) {
            return stepLen * 25.0 * p.lavaTuning();
        }
        if (curWater) {
            return stepLen * Math.max(1.0, p.liquidStep());
        }
        return stepLen;
    }

    private static double blockTransitionExtraCost(
        SurfaceInfo cur,
        double rise,
        boolean curLava,
        LineWalkPricing p
    ) {
        double extra = 0.0;
        if (rise > p.stepHeight() + 1.0E-4) {
            extra += p.jumpTuning() * Math.pow(rise, 1.5) + p.leapExtra();
        } else if (rise < -0.6001) {
            double drop = -rise;
            extra += drop <= 1.25 ? p.dropTuning() : p.fallTuning() * drop;
        }
        if ((cur.getFlags() & HyperlaneSurfaceEvaluator.SURF_HAZARD) != 0 && !curLava) {
            extra += p.hazardTuning();
        }
        return extra;
    }

    public static boolean hasDirectLineOfWalk(
        HyperlaneWorldState world,
        Vec3 from,
        Vec3 to,
        WalkCosts costs
    ) {
        if (from == null || to == null) {
            return false;
        }
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double dist3d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (!Double.isFinite(dist3d) || dist3d > 512.0) {
            return false;
        }

        WalkCosts activeCosts = costs != null ? costs : world.getMovementProfile();
        double stepHeight = activeCosts != null ? Math.max(0.6, activeCosts.stepHeight) : 0.6;
        int steps = Math.max(1, (int) Math.ceil(dist3d * 2.0));

        double prevX = from.x;
        double prevY = from.y;
        double prevZ = from.z;
        for (int s = 1; s <= steps; s++) {
            double t = (double) s / (double) steps;
            double curX = from.x + dx * t;
            double curY = from.y + dy * t;
            double curZ = from.z + dz * t;
            double nextTop = validateDirectWalkStep(world, prevX, prevY, prevZ, curX, curY, curZ, stepHeight);
            if (Double.isNaN(nextTop)) {
                return false;
            }
            prevX = curX;
            prevY = nextTop;
            prevZ = curZ;
        }
        return Math.abs(prevY - to.y) <= Math.max(0.75, stepHeight + 0.25);
    }

    private static double validateDirectWalkStep(
        HyperlaneWorldState world,
        double prevX,
        double prevY,
        double prevZ,
        double curX,
        double curY,
        double curZ,
        double stepHeight
    ) {
        double upperMinY = Math.min(prevY, curY) + stepHeight + EPS;
        double upperMaxY = Math.max(prevY, curY) + PLAYER_HEIGHT - EPS;
        if (upperMaxY > upperMinY) {
            AABB upperSweep = new AABB(
                Math.min(prevX, curX) - LINE_WALK_HALF_WIDTH,
                upperMinY,
                Math.min(prevZ, curZ) - LINE_WALK_HALF_WIDTH,
                Math.max(prevX, curX) + LINE_WALK_HALF_WIDTH,
                upperMaxY,
                Math.max(prevZ, curZ) + LINE_WALK_HALF_WIDTH
            );
            if (intersectsLoadedOrUnloaded(world, upperSweep)) {
                return Double.NaN;
            }
        }
        SurfaceInfo curSurf = world.querySurfaceAtPoint(curX, curY, curZ);
        if (curSurf == null) {
            return Double.NaN;
        }
        int dangerMask = HyperlaneSurfaceEvaluator.SURF_LAVA | HyperlaneSurfaceEvaluator.SURF_HAZARD;
        if ((curSurf.getFlags() & dangerMask) != 0) {
            return Double.NaN;
        }
        double floorDiff = curSurf.getTop() - prevY;
        if (floorDiff > stepHeight + 0.05 || floorDiff < -1.25) {
            return Double.NaN;
        }
        if (!world.isPassableBody(curX, curSurf.getTop() + EPS, curZ, LINE_WALK_HALF_WIDTH * 2.0, PLAYER_HEIGHT - EPS)) {
            return Double.NaN;
        }
        return curSurf.getTop();
    }

    public static boolean hasClearFlightCorridor(
        HyperlaneWorldState world,
        Vec3 from,
        Vec3 to,
        double margin
    ) {
        if (from == null || to == null) {
            return false;
        }
        double safeMargin = Math.clamp(margin, 0.0, 4.0);
        double halfW = PLAYER_HALF_WIDTH + safeMargin;
        double minRelY = -safeMargin;
        double maxRelY = PLAYER_HEIGHT + safeMargin;

        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (!Double.isFinite(dist) || dist > 1024.0) {
            return false;
        }
        int steps = Math.max(1, (int) Math.ceil(dist * 2.5));
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / (double) steps;
            double px = from.x + dx * t;
            double py = from.y + dy * t;
            double pz = from.z + dz * t;
            AABB box = new AABB(
                px - halfW + EPS,
                py + minRelY + EPS,
                pz - halfW + EPS,
                px + halfW - EPS,
                py + maxRelY - EPS,
                pz + halfW - EPS
            );
            if (intersectsLoadedOrUnloaded(world, box) || touchesFluidOrHazard(world, box)) {
                return false;
            }
        }
        return true;
    }

    public static double minObstacleClearance(
        HyperlaneWorldState world,
        Vec3 feetPos,
        double maxRadius
    ) {
        if (feetPos == null || !(maxRadius > 0.0)) {
            return 0.0;
        }
        int radius = Math.clamp((int) Math.ceil(maxRadius), 1, 15);
        double centerX = feetPos.x;
        double centerY = feetPos.y + 0.9;
        double centerZ = feetPos.z;
        int bx0 = Mth.floor(centerX);
        int by0 = Mth.floor(centerY);
        int bz0 = Mth.floor(centerZ);

        double minDistSq = maxRadius * maxRadius;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius + 2) {
                    continue;
                }
                int bx = bx0 + dx;
                int bz = bz0 + dz;
                if (!world.isChunkLoaded(bx >> 4, bz >> 4)) {
                    continue;
                }
                double colDistSq = minColumnClearanceSq(world, centerX, centerY, centerZ, bx, by0, bz, radius, minDistSq);
                if (colDistSq < minDistSq) {
                    minDistSq = colDistSq;
                }
            }
        }
        return Math.min(maxRadius, Math.sqrt(minDistSq));
    }

    private static double minColumnClearanceSq(
        HyperlaneWorldState world,
        double centerX,
        double centerY,
        double centerZ,
        int bx,
        int by0,
        int bz,
        int radius,
        double currentBestSq
    ) {
        double bestSq = currentBestSq;
        for (int dy = -radius; dy <= radius; dy++) {
            int by = by0 + dy;
            HyperlaneBlockEntry entry = world.getBlockEntryAt(bx, by, bz);
            if (entry.isAir()) {
                continue;
            }
            if (entry.collisionBoxes.isEmpty() && !entry.isLiquid() && !entry.isHazard()) {
                continue;
            }
            double ox = centerX - Mth.clamp(centerX, bx, bx + 1.0);
            double oy = centerY - Mth.clamp(centerY, by, by + 1.0);
            double oz = centerZ - Mth.clamp(centerZ, bz, bz + 1.0);
            double dSq = ox * ox + oy * oy + oz * oz;
            if (dSq < bestSq) {
                bestSq = dSq;
            }
        }
        return bestSq;
    }

    private static boolean intersectsLoadedOrUnloaded(HyperlaneWorldState world, AABB box) {
        int minCx = Mth.floor(box.minX) >> 4;
        int maxCx = Mth.floor(box.maxX) >> 4;
        int minCz = Mth.floor(box.minZ) >> 4;
        int maxCz = Mth.floor(box.maxZ) >> 4;
        for (int cx = minCx; cx <= maxCx; cx++) {
            for (int cz = minCz; cz <= maxCz; cz++) {
                if (!world.isChunkLoaded(cx, cz)) {
                    return true;
                }
            }
        }
        return world.intersectsCollision(box);
    }

    private static boolean touchesFluidOrHazard(HyperlaneWorldState world, AABB box) {
        int minX = Mth.floor(box.minX);
        int maxX = Mth.floor(box.maxX);
        int minY = Mth.floor(box.minY);
        int maxY = Mth.floor(box.maxY);
        int minZ = Mth.floor(box.minZ);
        int maxZ = Mth.floor(box.maxZ);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (columnTouchesFluidOrHazard(world, x, z, minY, maxY)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean columnTouchesFluidOrHazard(HyperlaneWorldState world, int x, int z, int minY, int maxY) {
        for (int y = minY; y <= maxY; y++) {
            HyperlaneBlockEntry entry = world.getBlockEntryAt(x, y, z);
            if (entry.isLiquid() || entry.isDamageHazard()) {
                return true;
            }
        }
        return false;
    }

    public static byte[] serializeLineCheckResponse(NativePathfinderBridge.LineCheck check) {
        if (check == null) {
            return new byte[]{0, 1, 0};
        }
        return new byte[]{
            (byte) (check.isExists() ? 1 : 0),
            (byte) (check.hasBigYChange() ? 1 : 0),
            (byte) (check.hasLiquid() ? 1 : 0)
        };
    }

    public static byte[] serializeMeasureLineWalkCostResponse(Double cost) {
        if (cost == null || !Double.isFinite(cost)) {
            return new byte[]{0};
        }
        return new HyperlaneBinaryCodec.Writer(9)
            .writeU8(1)
            .writeF64(cost)
            .toByteArray();
    }
}
