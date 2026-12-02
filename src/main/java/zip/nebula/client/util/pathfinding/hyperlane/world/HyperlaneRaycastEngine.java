package zip.nebula.client.util.pathfinding.hyperlane.world;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.aotv.AotvLanding;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpStop;
import zip.nebula.client.util.rotation.core.Rotation;

public final class HyperlaneRaycastEngine {
    private static final int ETHERWARP_SPACE_MASK =
        HyperlaneBlockEntry.FLAG_PASSABLE_DECORATION | HyperlaneBlockEntry.FLAG_SMALL_SOLID;
    private static final int AOTV_STEP_PASSABLE_FLAGS =
        HyperlaneBlockEntry.FLAG_NON_SUPPORTING | HyperlaneBlockEntry.FLAG_HALF_SLAB;
    private static final double PLAYER_HALF_WIDTH = 0.3;
    private static final double PLAYER_HEIGHT = 1.8;

    private HyperlaneRaycastEngine() {
    }

    public static boolean isEtherwarpLandingValid(HyperlaneWorldState world, int x, int y, int z) {
        if (!world.isChunkLoaded(x >> 4, z >> 4)) {
            return false;
        }
        HyperlaneBlockEntry target = world.getBlockEntryAt(x, y, z);
        if ((target.flags & HyperlaneBlockEntry.FLAG_PASSABLE_DECORATION) != 0) {
            return false;
        }
        int baseY = ((target.flags & HyperlaneBlockEntry.FLAG_TALL_BARRIER) != 0) ? (y + 1) : y;
        return checkEtherwarpSpaceAbove(world, x, baseY, z);
    }

    private static boolean checkEtherwarpSpaceAbove(HyperlaneWorldState world, int x, int baseY, int z) {
        int footY = baseY + 1;
        int headY = baseY + 2;
        HyperlaneBlockEntry foot = world.getBlockEntryAt(x, footY, z);
        if ((foot.flags & ETHERWARP_SPACE_MASK) != HyperlaneBlockEntry.FLAG_PASSABLE_DECORATION) {
            return false;
        }
        if (world.isEntityBlocked(x, footY, z)) {
            return false;
        }
        HyperlaneBlockEntry head = world.getBlockEntryAt(x, headY, z);
        if ((head.flags & ETHERWARP_SPACE_MASK) != HyperlaneBlockEntry.FLAG_PASSABLE_DECORATION) {
            return false;
        }
        return !world.isEntityBlocked(x, headY, z);
    }

    private static final class SingleEtherwarpHit {
        final int targetX;
        final int targetY;
        final int targetZ;
        final boolean landable;

        SingleEtherwarpHit(int targetX, int targetY, int targetZ, boolean landable) {
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
            this.landable = landable;
        }
    }

    public static EtherwarpStop raycastEtherwarp(
        HyperlaneWorldState world,
        Vec3 eyePos,
        Rotation rotation,
        double range,
        float jitterDeg
    ) {
        if (eyePos == null || rotation == null || !(range > 0.0) || !Double.isFinite(range)) {
            return null;
        }
        float yaw = rotation.getYaw();
        float pitch = rotation.getPitch();
        SingleEtherwarpHit primary = traceSingleEtherwarpRay(world, eyePos, yaw, pitch, range);
        if (primary == null) {
            return null;
        }

        boolean steady;
        if (!(jitterDeg > 0.0F)) {
            steady = true;
        } else if (!primary.landable) {
            steady = false;
        } else {
            float pitchClamped = Mth.clamp(pitch, -90.0F, 90.0F);
            float pitchMinus = Mth.clamp(pitch - jitterDeg, -90.0F, 90.0F);
            float pitchPlus = Mth.clamp(pitch + jitterDeg, -90.0F, 90.0F);
            float yawMinus = yaw - jitterDeg;
            float yawPlus = yaw + jitterDeg;

            steady = matchesLandableTarget(world, eyePos, yawMinus, pitchClamped, range, primary)
                && matchesLandableTarget(world, eyePos, yawPlus, pitchClamped, range, primary)
                && matchesLandableTarget(world, eyePos, yaw, pitchMinus, range, primary)
                && matchesLandableTarget(world, eyePos, yaw, pitchPlus, range, primary)
                && matchesLandableTarget(world, eyePos, yawMinus, pitchMinus, range, primary)
                && matchesLandableTarget(world, eyePos, yawMinus, pitchPlus, range, primary)
                && matchesLandableTarget(world, eyePos, yawPlus, pitchMinus, range, primary)
                && matchesLandableTarget(world, eyePos, yawPlus, pitchPlus, range, primary);
        }

        return new EtherwarpStop(
            new BlockPos(primary.targetX, primary.targetY, primary.targetZ),
            primary.landable,
            steady
        );
    }

    private static boolean matchesLandableTarget(
        HyperlaneWorldState world,
        Vec3 eyePos,
        float yaw,
        float pitch,
        double range,
        SingleEtherwarpHit expected
    ) {
        SingleEtherwarpHit hit = traceSingleEtherwarpRay(world, eyePos, yaw, pitch, range);
        return hit != null
            && hit.landable
            && hit.targetX == expected.targetX
            && hit.targetY == expected.targetY
            && hit.targetZ == expected.targetZ;
    }

    private static SingleEtherwarpHit traceSingleEtherwarpRay(
        HyperlaneWorldState world,
        Vec3 eyePos,
        float yaw,
        float pitch,
        double range
    ) {
        Vec3 dir = directionFromYawPitch(yaw, pitch);
        double dx = dir.x;
        double dy = dir.y;
        double dz = dir.z;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-9) {
            return null;
        }
        dx /= len;
        dy /= len;
        dz /= len;

        double maxRange = Math.min(range, 256.0);
        int vx = Mth.floor(eyePos.x);
        int vy = Mth.floor(eyePos.y);
        int vz = Mth.floor(eyePos.z);

        int stepX = dx > 0.0 ? 1 : (dx < 0.0 ? -1 : 0);
        int stepY = dy > 0.0 ? 1 : (dy < 0.0 ? -1 : 0);
        int stepZ = dz > 0.0 ? 1 : (dz < 0.0 ? -1 : 0);

        double tDeltaX = stepX != 0 ? Math.abs(1.0 / dx) : Double.POSITIVE_INFINITY;
        double tDeltaY = stepY != 0 ? Math.abs(1.0 / dy) : Double.POSITIVE_INFINITY;
        double tDeltaZ = stepZ != 0 ? Math.abs(1.0 / dz) : Double.POSITIVE_INFINITY;

        double tMaxX = stepX > 0
            ? ((vx + 1.0 - eyePos.x) * tDeltaX)
            : (stepX < 0 ? ((eyePos.x - vx) * tDeltaX) : Double.POSITIVE_INFINITY);
        double tMaxY = stepY > 0
            ? ((vy + 1.0 - eyePos.y) * tDeltaY)
            : (stepY < 0 ? ((eyePos.y - vy) * tDeltaY) : Double.POSITIVE_INFINITY);
        double tMaxZ = stepZ > 0
            ? ((vz + 1.0 - eyePos.z) * tDeltaZ)
            : (stepZ < 0 ? ((eyePos.z - vz) * tDeltaZ) : Double.POSITIVE_INFINITY);

        double t = 0.0;
        int maxIterations = (int) Math.ceil(maxRange * 3.0) + 8;
        for (int iter = 0; iter < maxIterations && t <= maxRange; iter++) {
            if (!world.isChunkLoaded(vx >> 4, vz >> 4)) {
                return new SingleEtherwarpHit(vx, vy, vz, false);
            }
            HyperlaneBlockEntry entry = world.getBlockEntryAt(vx, vy, vz);
            if ((entry.flags & HyperlaneBlockEntry.FLAG_PASSABLE_DECORATION) == 0) {
                int targetY = ((entry.flags & HyperlaneBlockEntry.FLAG_TALL_BARRIER) != 0) ? (vy + 1) : vy;
                boolean landable = checkEtherwarpSpaceAbove(world, vx, targetY, vz);
                return new SingleEtherwarpHit(vx, targetY, vz, landable);
            }

            if (tMaxX < tMaxY) {
                if (tMaxX < tMaxZ) {
                    t = tMaxX;
                    tMaxX += tDeltaX;
                    vx += stepX;
                } else {
                    t = tMaxZ;
                    tMaxZ += tDeltaZ;
                    vz += stepZ;
                }
            } else {
                if (tMaxY < tMaxZ) {
                    t = tMaxY;
                    tMaxY += tDeltaY;
                    vy += stepY;
                } else {
                    t = tMaxZ;
                    tMaxZ += tDeltaZ;
                    vz += stepZ;
                }
            }
        }
        return null;
    }

    public static AotvLanding raycastTeleport(
        HyperlaneWorldState world,
        Vec3 feet,
        double eyeHeight,
        Rotation rotation,
        int distanceBlocks
    ) {
        if (feet == null || rotation == null || !Double.isFinite(eyeHeight)) {
            return null;
        }
        int clampedBlocks = Math.max(0, Math.min(distanceBlocks, 256));
        int totalSteps = clampedBlocks * 100;
        if (totalSteps <= 0) {
            return null;
        }

        Vec3 dir = directionFromYawPitch(rotation.getYaw(), rotation.getPitch());
        double startX = feet.x;
        double startY = feet.y + eyeHeight;
        double startZ = feet.z;
        double headExtra = Math.max(0.0, PLAYER_HEIGHT - eyeHeight);

        double stepX = dir.x * 0.01;
        double stepY = dir.y * 0.01;
        double stepZ = dir.z * 0.01;

        int completedSteps = 0;
        for (int step = 0; step < totalSteps; step++) {
            double px = startX + stepX * step;
            double py = startY + stepY * step;
            double pz = startZ + stepZ * step;
            if (isAotvRayPointBlocked(world, px, py, pz, true)
                || isAotvRayPointBlocked(world, px, py + headExtra, pz, true)) {
                if (step == 0) {
                    return null;
                }
                completedSteps = step - 1;
                return resolveAotvLanding(world, startX, startY, startZ, dir, headExtra, completedSteps, totalSteps);
            }
            completedSteps = step + 1;
        }

        return resolveAotvLanding(world, startX, startY, startZ, dir, headExtra, completedSteps, totalSteps);
    }

    private static AotvLanding resolveAotvLanding(
        HyperlaneWorldState world,
        double startX,
        double startY,
        double startZ,
        Vec3 dir,
        double headExtra,
        int completedSteps,
        int totalSteps
    ) {
        if (completedSteps <= 0) {
            return null;
        }
        int wholeBlocks = completedSteps / 100;
        for (int candidateBlockDist = wholeBlocks; candidateBlockDist >= 0; candidateBlockDist--) {
            double candX = candidateBlockDist > 0 ? (startX + dir.x * candidateBlockDist) : (startX + dir.x * (completedSteps * 0.01));
            double candY = candidateBlockDist > 0 ? (startY + dir.y * candidateBlockDist) : (startY + dir.y * (completedSteps * 0.01));
            double candZ = candidateBlockDist > 0 ? (startZ + dir.z * candidateBlockDist) : (startZ + dir.z * (completedSteps * 0.01));

            if (isAotvRayPointBlocked(world, candX, candY, candZ, false)
                || isAotvRayPointBlocked(world, candX, candY + headExtra, candZ, false)) {
                if (candidateBlockDist == 0) {
                    return null;
                }
                continue;
            }

            Vec3 snappedFeet = snapAotvLandingFeet(world, candX, candY, candZ);
            if (snappedFeet != null) {
                boolean full = completedSteps >= totalSteps && candidateBlockDist == (totalSteps / 100);
                return new AotvLanding(snappedFeet, full);
            }
            if (candidateBlockDist == 0) {
                break;
            }
        }
        return null;
    }

    private static Vec3 snapAotvLandingFeet(HyperlaneWorldState world, double rx, double ry, double rz) {
        int bx = Mth.floor(rx);
        int by = Mth.floor(ry);
        int bz = Mth.floor(rz);
        if (!world.isChunkLoaded(bx >> 4, bz >> 4)) {
            return null;
        }

        List<AABB> belowBoxes = world.getWorldCollisionBoxes(bx, by - 1, bz);
        boolean emptyBelow = belowBoxes.isEmpty() && !world.isEntityBlocked(bx, by - 1, bz);
        double feetY = emptyBelow ? (by - 1.0) : (double) by;
        int baseFeetY = Mth.floor(feetY);

        if (world.isEntityBlocked(bx, baseFeetY, bz) || world.isEntityBlocked(bx, baseFeetY + 1, bz)) {
            return null;
        }

        double fx = bx + 0.5;
        double fz = bz + 0.5;
        AABB bodyBox = new AABB(
            fx - PLAYER_HALF_WIDTH + 1.0E-5,
            feetY + 1.0E-5,
            fz - PLAYER_HALF_WIDTH + 1.0E-5,
            fx + PLAYER_HALF_WIDTH - 1.0E-5,
            feetY + PLAYER_HEIGHT - 1.0E-5,
            fz + PLAYER_HALF_WIDTH - 1.0E-5
        );

        if (intersectsColumnBoxes(world, bx, baseFeetY, bz, bodyBox)
            || intersectsColumnBoxes(world, bx, baseFeetY + 1, bz, bodyBox)) {
            if (emptyBelow) {
                double higherFeetY = by;
                AABB higherBox = new AABB(
                    fx - PLAYER_HALF_WIDTH + 1.0E-5,
                    higherFeetY + 1.0E-5,
                    fz - PLAYER_HALF_WIDTH + 1.0E-5,
                    fx + PLAYER_HALF_WIDTH - 1.0E-5,
                    higherFeetY + PLAYER_HEIGHT - 1.0E-5,
                    fz + PLAYER_HALF_WIDTH - 1.0E-5
                );
                if (!world.isEntityBlocked(bx, by, bz)
                    && !world.isEntityBlocked(bx, by + 1, bz)
                    && !intersectsColumnBoxes(world, bx, by, bz, higherBox)
                    && !intersectsColumnBoxes(world, bx, by + 1, bz, higherBox)) {
                    return new Vec3(fx, higherFeetY, fz);
                }
            }
            return null;
        }
        return new Vec3(fx, feetY, fz);
    }

    private static boolean intersectsColumnBoxes(
        HyperlaneWorldState world,
        int bx,
        int by,
        int bz,
        AABB worldBodyBox
    ) {
        HyperlaneBlockEntry entry = world.getBlockEntryAt(bx, by, bz);
        if (entry.collisionBoxes.isEmpty()) {
            return false;
        }
        for (int i = 0, n = entry.collisionBoxes.size(); i < n; i++) {
            AABB local = entry.collisionBoxes.get(i);
            if (worldBodyBox.maxX > bx + local.minX && worldBodyBox.minX < bx + local.maxX
                && worldBodyBox.maxY > by + local.minY && worldBodyBox.minY < by + local.maxY
                && worldBodyBox.maxZ > bz + local.minZ && worldBodyBox.minZ < bz + local.maxZ) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAotvRayPointBlocked(
        HyperlaneWorldState world,
        double px,
        double py,
        double pz,
        boolean skipHalfSlabs
    ) {
        int bx = Mth.floor(px);
        int by = Mth.floor(py);
        int bz = Mth.floor(pz);
        if (!world.isChunkLoaded(bx >> 4, bz >> 4)) {
            return true;
        }
        if (world.isEntityBlocked(bx, by, bz)) {
            return true;
        }
        HyperlaneBlockEntry entry = world.getBlockEntryAt(bx, by, bz);
        int passFlags = skipHalfSlabs ? AOTV_STEP_PASSABLE_FLAGS : HyperlaneBlockEntry.FLAG_NON_SUPPORTING;
        if (entry.walkabilityClass == 1 && (entry.flags & passFlags) != 0) {
            return false;
        }
        if (entry.collisionBoxes.isEmpty()) {
            return false;
        }
        double lx = px - bx;
        double ly = py - by;
        double lz = pz - bz;
        for (int i = 0, n = entry.collisionBoxes.size(); i < n; i++) {
            AABB box = entry.collisionBoxes.get(i);
            if (lx > box.minX && lx < box.maxX
                && ly > box.minY && ly < box.maxY
                && lz > box.minZ && lz < box.maxZ) {
                return true;
            }
        }
        return false;
    }

    private static Vec3 directionFromYawPitch(float yaw, float pitch) {
        float pitchRad = pitch * ((float) Math.PI / 180.0F);
        float yawRad = -yaw * ((float) Math.PI / 180.0F);
        float cosYaw = Mth.cos(yawRad);
        float sinYaw = Mth.sin(yawRad);
        float cosPitch = Mth.cos(pitchRad);
        float sinPitch = Mth.sin(pitchRad);
        return new Vec3((double) (sinYaw * cosPitch), (double) (-sinPitch), (double) (cosYaw * cosPitch));
    }

    public static byte[] serializeAotvResponse(AotvLanding landing) {
        if (landing == null) {
            return new byte[] { 0 };
        }
        return new HyperlaneBinaryCodec.Writer(26)
            .writeU8(1)
            .writeVec3(landing.getFeet())
            .writeBool(landing.isFull())
            .toByteArray();
    }

    public static byte[] serializeEtherwarpResponse(EtherwarpStop stop) {
        if (stop == null) {
            return new byte[] { 0 };
        }
        return new HyperlaneBinaryCodec.Writer(15)
            .writeU8(1)
            .writeBlockPos(stop.getTarget())
            .writeBool(stop.isLandable())
            .writeBool(stop.isSteady())
            .toByteArray();
    }
}
