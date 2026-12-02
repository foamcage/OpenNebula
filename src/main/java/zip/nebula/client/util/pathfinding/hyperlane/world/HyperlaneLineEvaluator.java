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
        double horizDist = Math.sqrt(dx * dx + dz * dz);
        int steps = Math.max(1, (int) Math.ceil(horizDist * 3.0));
        if (steps > 4096) {
            return new NativePathfinderBridge.LineCheck(false, bigY, false);
        }

        WalkCosts profile = world.getMovementProfile();
        double maxJump = profile != null ? Math.max(1.25, profile.getJumpHeight()) : 1.25;
        boolean hasLiquid = ((startSurf.getFlags() | endSurf.getFlags())
            & (HyperlaneSurfaceEvaluator.SURF_WATER | HyperlaneSurfaceEvaluator.SURF_LAVA)) != 0;

        double prevTop = startSurf.getTop();
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / (double) steps;
            double sx = from.x + dx * t;
            double sz = from.z + dz * t;
            double expectedY = prevTop;

            SurfaceInfo curSurf = world.querySurfaceAtPoint(sx, expectedY, sz);
            if (curSurf == null) {
                return new NativePathfinderBridge.LineCheck(false, bigY, hasLiquid);
            }
            double rise = curSurf.getTop() - prevTop;
            if (rise > maxJump + 0.0625 || rise < -3.25) {
                return new NativePathfinderBridge.LineCheck(false, bigY, hasLiquid);
            }
            double highTop = Math.max(prevTop, curSurf.getTop());
            if (!world.isPassableBody(sx, highTop + EPS, sz, PLAYER_HALF_WIDTH * 2.0, PLAYER_HEIGHT - EPS)) {
                return new NativePathfinderBridge.LineCheck(false, bigY, hasLiquid);
            }
            if ((curSurf.getFlags() & (HyperlaneSurfaceEvaluator.SURF_WATER | HyperlaneSurfaceEvaluator.SURF_LAVA)) != 0) {
                hasLiquid = true;
            }
            prevTop = curSurf.getTop();
        }

        if (Math.abs(prevTop - endSurf.getTop()) > 1.25) {
            return new NativePathfinderBridge.LineCheck(false, bigY, hasLiquid);
        }
        return new NativePathfinderBridge.LineCheck(true, bigY, hasLiquid);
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

        WalkCosts activeCosts = costs != null ? costs : world.getMovementProfile();
        double maxJump = activeCosts != null ? Math.max(1.25, activeCosts.getJumpHeight()) : 1.25;
        double stepHeight = activeCosts != null ? Math.max(0.6, activeCosts.stepHeight) : 0.6;
        double leapExtra = activeCosts != null ? activeCosts.getLeap() : 0.0;
        double liquidStep = activeCosts != null ? activeCosts.getLiquidStep() : 3.5;
        double liquidTransition = activeCosts != null ? activeCosts.getLiquidTransition() : 1.0;

        float jumpTuning = world.getTuningFloat("walk.jump", 6.0F);
        float dropTuning = world.getTuningFloat("walk.drop", 2.0F);
        float fallTuning = world.getTuningFloat("walk.fall", 4.0F);
        float sneakSpeed = Math.max(0.05F, world.getTuningFloat("walk.sneak_speed", 0.23F));
        float hazardTuning = world.getTuningFloat("walk.hazard", 20.0F);
        float lavaTuning = world.getTuningFloat("walk.lava", 1.0F);

        double dx = to.x - from.x;
        double dz = to.z - from.z;
        double horizDist = Math.sqrt(dx * dx + dz * dz);
        if (horizDist < 1.0E-5) {
            return Math.abs(endSurf.getTop() - startSurf.getTop()) <= maxJump ? 0.0 : null;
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
            if (cur == null) {
                return null;
            }
            double rise = cur.getTop() - prev.getTop();
            if (rise > maxJump + 0.0625 || rise < -8.0) {
                return null;
            }
            double highTop = Math.max(prev.getTop(), cur.getTop());
            boolean sneak = ((prev.getFlags() | cur.getFlags()) & HyperlaneSurfaceEvaluator.SURF_SNEAK_ONLY) != 0;
            double reqH = sneak && Math.abs(rise) <= stepHeight ? 1.5 : PLAYER_HEIGHT;
            if (!world.isPassableBody(sx, highTop + EPS, sz, PLAYER_HALF_WIDTH * 2.0, reqH - EPS)) {
                return null;
            }

            boolean curWater = (cur.getFlags() & HyperlaneSurfaceEvaluator.SURF_WATER) != 0;
            boolean prevWater = (prev.getFlags() & HyperlaneSurfaceEvaluator.SURF_WATER) != 0;
            boolean curLava = (cur.getFlags() & HyperlaneSurfaceEvaluator.SURF_LAVA) != 0;

            double segCost = stepLen;
            if (sneak) {
                segCost /= sneakSpeed;
            } else if (curLava) {
                segCost *= 25.0 * lavaTuning;
            } else if (curWater) {
                segCost *= Math.max(1.0, liquidStep);
            }

            if (curWater != prevWater) {
                segCost += liquidTransition;
            }

            if (!cur.getBlock().equals(prev.getBlock())) {
                if (rise > stepHeight + 1.0E-4) {
                    segCost += jumpTuning * Math.pow(rise, 1.5) + leapExtra;
                } else if (rise < -0.6001) {
                    double drop = -rise;
                    if (drop <= 1.25) {
                        segCost += dropTuning;
                    } else {
                        segCost += fallTuning * drop;
                    }
                }
                if ((cur.getFlags() & HyperlaneSurfaceEvaluator.SURF_HAZARD) != 0 && !curLava) {
                    segCost += hazardTuning;
                }
            }

            totalCost += segCost;
            prev = cur;
        }

        if (Math.abs(prev.getTop() - endSurf.getTop()) > 1.25) {
            return null;
        }
        return totalCost;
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

            double minX = Math.min(prevX, curX) - LINE_WALK_HALF_WIDTH;
            double maxX = Math.max(prevX, curX) + LINE_WALK_HALF_WIDTH;
            double minZ = Math.min(prevZ, curZ) - LINE_WALK_HALF_WIDTH;
            double maxZ = Math.max(prevZ, curZ) + LINE_WALK_HALF_WIDTH;

            double upperMinY = Math.min(prevY, curY) + stepHeight + EPS;
            double upperMaxY = Math.max(prevY, curY) + PLAYER_HEIGHT - EPS;
            if (upperMaxY > upperMinY) {
                AABB upperSweep = new AABB(minX, upperMinY, minZ, maxX, upperMaxY, maxZ);
                if (intersectsLoadedOrUnloaded(world, upperSweep)) {
                    return false;
                }
            }

            // Check that the step does not run into an unsteppable low wall above curY + 0.05 when floor doesn't rise
            SurfaceInfo curSurf = world.querySurfaceAtPoint(curX, curY, curZ);
            if (curSurf == null) {
                return false;
            }
            if ((curSurf.getFlags() & (HyperlaneSurfaceEvaluator.SURF_LAVA | HyperlaneSurfaceEvaluator.SURF_HAZARD)) != 0) {
                return false;
            }
            double floorDiff = curSurf.getTop() - prevY;
            if (floorDiff > stepHeight + 0.05 || floorDiff < -1.25) {
                return false;
            }
            if (!world.isPassableBody(curX, curSurf.getTop() + EPS, curZ, LINE_WALK_HALF_WIDTH * 2.0, PLAYER_HEIGHT - EPS)) {
                return false;
            }

            prevX = curX;
            prevY = curSurf.getTop();
            prevZ = curZ;
        }

        return Math.abs(prevY - to.y) <= Math.max(0.75, stepHeight + 0.25);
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
        double safeMargin = Math.max(0.0, Math.min(margin, 4.0));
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
        int r = Math.max(1, Math.min(15, (int) Math.ceil(maxRadius)));
        double centerX = feetPos.x;
        double centerY = feetPos.y + 0.9;
        double centerZ = feetPos.z;
        int bx0 = Mth.floor(centerX);
        int by0 = Mth.floor(centerY);
        int bz0 = Mth.floor(centerZ);

        double minDistSq = maxRadius * maxRadius;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (dx * dx + dz * dz > r * r + 2) {
                    continue;
                }
                int bx = bx0 + dx;
                int bz = bz0 + dz;
                if (!world.isChunkLoaded(bx >> 4, bz >> 4)) {
                    continue;
                }
                for (int dy = -r; dy <= r; dy++) {
                    int by = by0 + dy;
                    HyperlaneBlockEntry entry = world.getBlockEntryAt(bx, by, bz);
                    if (entry.isAir()) {
                        continue;
                    }
                    if (!entry.collisionBoxes.isEmpty() || entry.isLiquid() || entry.isHazard()) {
                        double clampedX = Mth.clamp(centerX, bx, bx + 1.0);
                        double clampedY = Mth.clamp(centerY, by, by + 1.0);
                        double clampedZ = Mth.clamp(centerZ, bz, bz + 1.0);
                        double ox = centerX - clampedX;
                        double oy = centerY - clampedY;
                        double oz = centerZ - clampedZ;
                        double dSq = ox * ox + oy * oy + oz * oz;
                        if (dSq < minDistSq) {
                            minDistSq = dSq;
                        }
                    }
                }
            }
        }
        return Math.min(maxRadius, Math.sqrt(minDistSq));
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
                for (int y = minY; y <= maxY; y++) {
                    HyperlaneBlockEntry entry = world.getBlockEntryAt(x, y, z);
                    if (entry.isLiquid() || entry.isDamageHazard()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static byte[] serializeLineCheckResponse(NativePathfinderBridge.LineCheck check) {
        if (check == null) {
            return new byte[] { 0, 1, 0 };
        }
        return new byte[] {
            (byte) (check.isExists() ? 1 : 0),
            (byte) (check.hasBigYChange() ? 1 : 0),
            (byte) (check.hasLiquid() ? 1 : 0)
        };
    }

    public static byte[] serializeMeasureLineWalkCostResponse(Double cost) {
        if (cost == null || !Double.isFinite(cost)) {
            return new byte[] { 0 };
        }
        return new HyperlaneBinaryCodec.Writer(9)
            .writeU8(1)
            .writeF64(cost)
            .toByteArray();
    }
}
