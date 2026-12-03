package zip.nebula.client.util.pathfinding.hyperlane.world;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;

public final class HyperlaneSurfaceEvaluator {
    public static final int SURF_WATER = 1;
    public static final int SURF_CLIMBABLE = 2;
    public static final int SURF_HAZARD = 4;
    public static final int SURF_SNEAK_ONLY = 8;
    public static final int SURF_FENCE = 16;
    public static final int SURF_LAVA = 32;

    private static final double PLAYER_HALF_WIDTH = 0.3;
    private static final double STANDING_HEIGHT = 1.8;
    private static final double SNEAK_HEIGHT = 1.5;
    private static final double EPS = 1.0E-4;
    private static final double[] NUDGE_OFFSETS = new double[]{0.0, -0.1875, 0.1875};

    private HyperlaneSurfaceEvaluator() {
    }

    public static SurfaceInfo querySurfaceAtBlock(HyperlaneWorldState world, int x, int y, int z) {
        if (!world.isChunkLoaded(x >> 4, z >> 4) || world.isEntityBlocked(x, y + 1, z)) {
            return null;
        }

        HyperlaneBlockEntry base = world.getBlockEntryAt(x, y, z);
        if (isSupportCandidate(base)) {
            SurfaceInfo solidSurf = evaluateSolidSupport(world, x, y, z, base);
            if (solidSurf != null) {
                return solidSurf;
            }
        }
        if (base.isClimbable()) {
            return evaluateClimbableSurface(world, x, y, z, base);
        }
        return base.isLiquid() ? evaluateLiquidSurface(world, x, y, z, base) : null;
    }

    private static boolean isSupportCandidate(HyperlaneBlockEntry entry) {
        if (entry.isAir()) {
            return false;
        }
        if (entry.isSolidStandable() || entry.isFenceOrWall() || entry.isLilyPad()) {
            return true;
        }
        if ((entry.isCarpet() || entry.isSnowLayer()) && entry.stepHeightSixteenths > 0) {
            return true;
        }
        return !entry.isNonSupporting() && !entry.collisionBoxes.isEmpty();
    }

    private static SurfaceInfo evaluateSolidSupport(
        HyperlaneWorldState world,
        int x,
        int y,
        int z,
        HyperlaneBlockEntry base
    ) {
        int flags = 0;
        double localTop = base.isFenceOrWall() && base.stepHeightSixteenths >= 24 ? 1.5 : base.getTopHeight();
        if (base.isFenceOrWall() && base.stepHeightSixteenths >= 24) {
            flags |= SURF_FENCE;
        }
        if (localTop <= 0.0) {
            return null;
        }

        double top = adjustTopForOverlay(world, x, y, z, localTop);
        int feetBlockY = Mth.floor(top + 0.01);
        if (world.isEntityBlocked(x, feetBlockY, z) || world.isEntityBlocked(x, feetBlockY + 1, z)) {
            return null;
        }

        Vec3 resolvedFeet = findClearStandingFeet(world, x, top, z, STANDING_HEIGHT);
        if (resolvedFeet == null) {
            resolvedFeet = findClearStandingFeet(world, x, top, z, SNEAK_HEIGHT);
            if (resolvedFeet == null) {
                return null;
            }
            flags |= SURF_SNEAK_ONLY;
        }

        HyperlaneBlockEntry atFeet = world.getBlockEntryAt(x, feetBlockY, z);
        HyperlaneBlockEntry atHead = world.getBlockEntryAt(x, feetBlockY + 1, z);
        flags |= collectEnvironmentFlags(base, atFeet, atHead);
        return new SurfaceInfo(new BlockPos(x, y, z), (double) ((float) top), flags, resolvedFeet);
    }

    private static double adjustTopForOverlay(HyperlaneWorldState world, int x, int y, int z, double localTop) {
        double top = y + localTop;
        if (Math.abs(localTop - 1.0) >= 1.0E-4) {
            return top;
        }
        HyperlaneBlockEntry above1 = world.getBlockEntryAt(x, y + 1, z);
        if (above1.isCarpet() || above1.isLilyPad()) {
            return (y + 1) + (1.0 / 16.0);
        }
        if (above1.isSnowLayer() && above1.walkabilityClass == 0 && above1.stepHeightSixteenths > 0) {
            return (y + 1) + (above1.stepHeightSixteenths / 16.0);
        }
        return top;
    }

    private static SurfaceInfo evaluateClimbableSurface(
        HyperlaneWorldState world,
        int x,
        int y,
        int z,
        HyperlaneBlockEntry base
    ) {
        if (world.isEntityBlocked(x, y, z) || world.isEntityBlocked(x, y + 1, z)) {
            return null;
        }
        double top = y;
        Vec3 feet = findClearStandingFeet(world, x, top, z, STANDING_HEIGHT);
        int flags = SURF_CLIMBABLE;
        if (feet == null) {
            feet = findClearStandingFeet(world, x, top, z, SNEAK_HEIGHT);
            if (feet == null) {
                return null;
            }
            flags |= SURF_SNEAK_ONLY;
        }
        HyperlaneBlockEntry above = world.getBlockEntryAt(x, y + 1, z);
        flags |= collectEnvironmentFlags(base, base, above);
        return new SurfaceInfo(new BlockPos(x, y, z), (double) ((float) top), flags, feet);
    }

    private static SurfaceInfo evaluateLiquidSurface(
        HyperlaneWorldState world,
        int x,
        int y,
        int z,
        HyperlaneBlockEntry base
    ) {
        HyperlaneBlockEntry below = world.getBlockEntryAt(x, y - 1, z);
        HyperlaneBlockEntry above = world.getBlockEntryAt(x, y + 1, z);
        if (isSupportCandidate(below) && !below.isLiquid() && !above.isLiquid()) {
            if (evaluateSolidSupport(world, x, y - 1, z, below) != null) {
                return null;
            }
        }
        if (above.isLiquid() || world.isEntityBlocked(x, y, z) || world.isEntityBlocked(x, y + 1, z)) {
            return null;
        }
        double top = y;
        Vec3 feet = findClearStandingFeet(world, x, top + 0.1, z, STANDING_HEIGHT - 0.1);
        if (feet == null) {
            return null;
        }
        int flags = collectEnvironmentFlags(base, base, above);
        return new SurfaceInfo(new BlockPos(x, y, z), (double) ((float) top), flags, new Vec3(feet.x, top, feet.z));
    }

    private static int collectEnvironmentFlags(
        HyperlaneBlockEntry support,
        HyperlaneBlockEntry feet,
        HyperlaneBlockEntry head
    ) {
        int flags = 0;
        if (support.isWater() || feet.isWater() || head.isWater()) {
            flags |= SURF_WATER;
        }
        if (support.isLava() || feet.isLava() || head.isLava()) {
            flags |= SURF_LAVA | SURF_HAZARD;
        }
        if (feet.isClimbable() || head.isClimbable()) {
            flags |= SURF_CLIMBABLE;
        }
        if (support.isHazard() || feet.isHazard() || head.isHazard()) {
            flags |= SURF_HAZARD;
        }
        return flags;
    }

    private static Vec3 findClearStandingFeet(
        HyperlaneWorldState world,
        int blockX,
        double topY,
        int blockZ,
        double height
    ) {
        for (int ix = 0; ix < NUDGE_OFFSETS.length; ix++) {
            for (int iz = 0; iz < NUDGE_OFFSETS.length; iz++) {
                double fx = blockX + 0.5 + NUDGE_OFFSETS[ix];
                double fz = blockZ + 0.5 + NUDGE_OFFSETS[iz];
                if (hasStandingSupportUnderBox(world, fx, topY, fz)
                    && world.isPassableBody(fx, topY + EPS, fz, PLAYER_HALF_WIDTH * 2.0, height - EPS)) {
                    return new Vec3(fx, (double) ((float) topY), fz);
                }
            }
        }
        return null;
    }

    private static boolean hasStandingSupportUnderBox(HyperlaneWorldState world, double fx, double topY, double fz) {
        int bx = Mth.floor(fx);
        int bz = Mth.floor(fz);
        int checkY = Mth.floor(topY - 0.05);
        HyperlaneBlockEntry at = world.getBlockEntryAt(bx, checkY, bz);
        if (at.isClimbable() || at.isLiquid() || at.isCarpet() || at.isLilyPad() || at.isFenceOrWall()) {
            return true;
        }
        AABB probe = new AABB(
            fx - PLAYER_HALF_WIDTH + EPS,
            topY - 0.125,
            fz - PLAYER_HALF_WIDTH + EPS,
            fx + PLAYER_HALF_WIDTH - EPS,
            topY + 0.02,
            fz + PLAYER_HALF_WIDTH - EPS
        );
        return world.intersectsCollision(probe);
    }

    public static SurfaceInfo querySurfaceAtPoint(HyperlaneWorldState world, double x, double y, double z) {
        int centerBx = Mth.floor(x);
        int centerBz = Mth.floor(z);
        int baseBy = Mth.floor(y);

        SurfaceInfo bestPrimary = findBestInColumn(world, centerBx, centerBz, baseBy, y);
        if (bestPrimary != null && Math.abs(bestPrimary.getTop() - y) <= 1.25) {
            return bestPrimary;
        }

        int minBx = Mth.floor(x - PLAYER_HALF_WIDTH);
        int maxBx = Mth.floor(x + PLAYER_HALF_WIDTH);
        int minBz = Mth.floor(z - PLAYER_HALF_WIDTH);
        int maxBz = Mth.floor(z + PLAYER_HALF_WIDTH);

        SurfaceInfo best = bestPrimary;
        double bestScore = best != null ? scoreSurfaceCandidate(best, x, y, z, true) : Double.POSITIVE_INFINITY;
        for (int bx = minBx; bx <= maxBx; bx++) {
            for (int bz = minBz; bz <= maxBz; bz++) {
                if (bx == centerBx && bz == centerBz) {
                    continue;
                }
                SurfaceInfo cand = findBestInColumn(world, bx, bz, baseBy, y);
                if (cand == null) {
                    continue;
                }
                double score = scoreSurfaceCandidate(cand, x, y, z, false);
                if (score < bestScore) {
                    bestScore = score;
                    best = cand;
                }
            }
        }
        return best;
    }

    private static SurfaceInfo findBestInColumn(
        HyperlaneWorldState world,
        int bx,
        int bz,
        int baseBy,
        double queryY
    ) {
        SurfaceInfo best = null;
        double bestDiff = Double.POSITIVE_INFINITY;
        for (int dy = 1; dy >= -4; dy--) {
            SurfaceInfo surf = querySurfaceAtBlock(world, bx, baseBy + dy, bz);
            if (surf == null) {
                continue;
            }
            double delta = surf.getTop() - queryY;
            if (delta > 1.6 || delta < -3.75) {
                continue;
            }
            double absDiff = Math.abs(delta) + (delta > 0.25 ? 0.35 : 0.0);
            if (absDiff < bestDiff) {
                bestDiff = absDiff;
                best = surf;
            }
        }
        return best;
    }

    private static double scoreSurfaceCandidate(
        SurfaceInfo cand,
        double qx,
        double qy,
        double qz,
        boolean primaryColumn
    ) {
        double dy = Math.abs(cand.getTop() - qy);
        double horiz = Math.hypot(cand.getFeet().x - qx, cand.getFeet().z - qz);
        return dy + (primaryColumn ? 0.0 : 0.25 + horiz * 0.25);
    }

    public static List<NativePathfinderBridge.EdgeInfo> getWalkGraphEdges(
        HyperlaneWorldState world,
        BlockPos pos,
        WalkCosts costs
    ) {
        List<NativePathfinderBridge.EdgeInfo> edges = new ArrayList<>(8);
        if (pos == null) {
            return edges;
        }
        SurfaceInfo from = resolveOriginSurface(world, pos);
        if (from == null) {
            return edges;
        }

        float maxJump = costs != null ? Math.max(1.25F, costs.getJumpHeight()) : 1.25F;
        float maxStep = costs != null ? Math.max(0.6F, costs.stepHeight) : 0.6F;
        int sx = from.getBlock().getX();
        int sy = from.getBlock().getY();
        int sz = from.getBlock().getZ();
        double fromTop = from.getTop();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                SurfaceInfo neighbor = findBestNeighborSurface(world, from, sx + dx, sy, sz + dz, dx, dz, maxJump, maxStep);
                if (neighbor != null) {
                    float rise = (float) (neighbor.getTop() - fromTop);
                    int kind = classifyWalkEdgeKind(from, neighbor, rise, maxStep);
                    edges.add(new NativePathfinderBridge.EdgeInfo(neighbor.getBlock(), rise, kind));
                }
            }
        }
        return edges;
    }

    private static SurfaceInfo resolveOriginSurface(HyperlaneWorldState world, BlockPos pos) {
        SurfaceInfo from = querySurfaceAtBlock(world, pos.getX(), pos.getY(), pos.getZ());
        return from != null ? from : querySurfaceAtBlock(world, pos.getX(), pos.getY() - 1, pos.getZ());
    }

    private static SurfaceInfo findBestNeighborSurface(
        HyperlaneWorldState world,
        SurfaceInfo from,
        int nx,
        int sy,
        int nz,
        int dx,
        int dz,
        float maxJump,
        float maxStep
    ) {
        if (!world.isChunkLoaded(nx >> 4, nz >> 4)) {
            return null;
        }
        double fromTop = from.getTop();
        for (int ty = sy + 2; ty >= sy - 6; ty--) {
            SurfaceInfo cand = querySurfaceAtBlock(world, nx, ty, nz);
            if (cand == null || cand.getTop() - fromTop > maxJump + 0.0625) {
                continue;
            }
            if (canStepBetweenSurfaces(world, from, cand, dx, dz, maxStep)) {
                return cand;
            }
        }
        return null;
    }

    private static int classifyWalkEdgeKind(SurfaceInfo from, SurfaceInfo to, float rise, float maxStep) {
        int specialMask = SURF_WATER | SURF_LAVA | SURF_CLIMBABLE;
        if (((to.getFlags() | from.getFlags()) & specialMask) != 0) {
            return 3;
        }
        if (rise > maxStep + 1.0E-4F) {
            return 1;
        }
        return rise < -0.625F ? 2 : 0;
    }

    public static boolean canStepBetweenSurfaces(
        HyperlaneWorldState world,
        SurfaceInfo from,
        SurfaceInfo to,
        int dx,
        int dz,
        float stepHeight
    ) {
        double lowTop = Math.min(from.getTop(), to.getTop());
        double highTop = Math.max(from.getTop(), to.getTop());
        boolean allowSneak = ((from.getFlags() | to.getFlags()) & SURF_SNEAK_ONLY) != 0
            && Math.abs(to.getTop() - from.getTop()) <= 0.625;
        double reqHeight = allowSneak ? SNEAK_HEIGHT : STANDING_HEIGHT;
        double ceilingTop = highTop + reqHeight - EPS;

        double fromCheckBase = from.getTop() + EPS;
        if (ceilingTop > fromCheckBase
            && !world.isPassableBody(
                from.getFeet().x,
                fromCheckBase,
                from.getFeet().z,
                PLAYER_HALF_WIDTH * 2.0,
                ceilingTop - fromCheckBase
            )) {
            return false;
        }
        double toCheckBase = to.getTop() + EPS;
        if (ceilingTop > toCheckBase
            && !world.isPassableBody(
                to.getFeet().x,
                toCheckBase,
                to.getFeet().z,
                PLAYER_HALF_WIDTH * 2.0,
                ceilingTop - toCheckBase
            )) {
            return false;
        }
        double midX = (from.getFeet().x + to.getFeet().x) * 0.5;
        double midZ = (from.getFeet().z + to.getFeet().z) * 0.5;
        double midBase = highTop + EPS;
        if (ceilingTop > midBase
            && !world.isPassableBody(
                midX,
                midBase,
                midZ,
                PLAYER_HALF_WIDTH * 2.0,
                ceilingTop - midBase
            )) {
            return false;
        }
        if (dx != 0 && dz != 0) {
            return hasDiagonalCornerClearance(world, from, dx, dz, lowTop, stepHeight, ceilingTop);
        }
        return true;
    }

    private static boolean hasDiagonalCornerClearance(
        HyperlaneWorldState world,
        SurfaceInfo from,
        int dx,
        int dz,
        double lowTop,
        float stepHeight,
        double ceilingTop
    ) {
        double cornerBase = lowTop + Math.max(0.6, stepHeight) + EPS;
        double cornerSpan = ceilingTop - cornerBase;
        if (cornerSpan <= EPS) {
            return true;
        }
        double c1x = from.getBlock().getX() + dx + 0.5;
        double c1z = from.getBlock().getZ() + 0.5;
        double c2x = from.getBlock().getX() + 0.5;
        double c2z = from.getBlock().getZ() + dz + 0.5;
        return world.isPassableBody(c1x, cornerBase, c1z, PLAYER_HALF_WIDTH * 2.0, cornerSpan)
            && world.isPassableBody(c2x, cornerBase, c2z, PLAYER_HALF_WIDTH * 2.0, cornerSpan);
    }

    public static byte[] serializeSurfaceResponse(SurfaceInfo info) {
        if (info == null) {
            return new byte[]{0};
        }
        return new HyperlaneBinaryCodec.Writer(43)
            .writeU8(1)
            .writeBlockPos(info.getBlock())
            .writeF32((float) info.getTop())
            .writeU16(info.getFlags())
            .writeVec3(info.getFeet())
            .toByteArray();
    }

    public static byte[] serializeWalkEdgesResponse(List<NativePathfinderBridge.EdgeInfo> edges) {
        int count = Math.min(edges.size(), 0xFFFF);
        HyperlaneBinaryCodec.Writer writer = new HyperlaneBinaryCodec.Writer(2 + count * 17);
        writer.writeU16(count);
        for (int i = 0; i < count; i++) {
            NativePathfinderBridge.EdgeInfo e = edges.get(i);
            writer.writeBlockPos(e.getTo()).writeF32(e.getRise()).writeU8(e.getKind());
        }
        return writer.toByteArray();
    }
}
