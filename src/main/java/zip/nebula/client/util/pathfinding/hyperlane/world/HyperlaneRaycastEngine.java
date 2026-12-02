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

    private record SingleEtherwarpHit(int targetX, int targetY, int targetZ, boolean landable) {
    }

    private static final class DdaCursor {
        int vx;
        int vy;
        int vz;
        final int stepX;
        final int stepY;
        final int stepZ;
        final double tDeltaX;
        final double tDeltaY;
        final double tDeltaZ;
        double tMaxX;
        double tMaxY;
        double tMaxZ;
        double t;

        DdaCursor(Vec3 eyePos, double dx, double dy, double dz) {
            this.vx = Mth.floor(eyePos.x);
            this.vy = Mth.floor(eyePos.y);
            this.vz = Mth.floor(eyePos.z);
            this.stepX = axisStep(dx);
            this.stepY = axisStep(dy);
            this.stepZ = axisStep(dz);
            this.tDeltaX = this.stepX != 0 ? Math.abs(1.0 / dx) : Double.POSITIVE_INFINITY;
            this.tDeltaY = this.stepY != 0 ? Math.abs(1.0 / dy) : Double.POSITIVE_INFINITY;
            this.tDeltaZ = this.stepZ != 0 ? Math.abs(1.0 / dz) : Double.POSITIVE_INFINITY;
            this.tMaxX = initialTMax(this.vx, this.stepX, eyePos.x, this.tDeltaX);
            this.tMaxY = initialTMax(this.vy, this.stepY, eyePos.y, this.tDeltaY);
            this.tMaxZ = initialTMax(this.vz, this.stepZ, eyePos.z, this.tDeltaZ);
        }

        void advanceNextVoxel() {
            if (this.tMaxX < this.tMaxY && this.tMaxX < this.tMaxZ) {
                this.t = this.tMaxX;
                this.tMaxX += this.tDeltaX;
                this.vx += this.stepX;
                return;
            }
            if (this.tMaxY < this.tMaxZ) {
                this.t = this.tMaxY;
                this.tMaxY += this.tDeltaY;
                this.vy += this.stepY;
                return;
            }
            this.t = this.tMaxZ;
            this.tMaxZ += this.tDeltaZ;
            this.vz += this.stepZ;
        }
    }

    private HyperlaneRaycastEngine() {
    }

    private static int axisStep(double delta) {
        if (delta > 0.0) {
            return 1;
        }
        return delta < 0.0 ? -1 : 0;
    }

    private static double initialTMax(int voxel, int step, double origin, double tDelta) {
        if (step > 0) {
            return (voxel + 1.0 - origin) * tDelta;
        }
        if (step < 0) {
            return (origin - voxel) * tDelta;
        }
        return Double.POSITIVE_INFINITY;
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

        boolean steady = isJitterSteady(world, eyePos, yaw, pitch, range, jitterDeg, primary);
        return new EtherwarpStop(
            new BlockPos(primary.targetX(), primary.targetY(), primary.targetZ()),
            primary.landable(),
            steady
        );
    }

    private static boolean isJitterSteady(
        HyperlaneWorldState world,
        Vec3 eyePos,
        float yaw,
        float pitch,
        double range,
        float jitterDeg,
        SingleEtherwarpHit primary
    ) {
        if (!(jitterDeg > 0.0F)) {
            return true;
        }
        if (!primary.landable()) {
            return false;
        }
        float pitchClamped = Mth.clamp(pitch, -90.0F, 90.0F);
        float pitchMinus = Mth.clamp(pitch - jitterDeg, -90.0F, 90.0F);
        float pitchPlus = Mth.clamp(pitch + jitterDeg, -90.0F, 90.0F);
        float yawMinus = yaw - jitterDeg;
        float yawPlus = yaw + jitterDeg;

        return matchesLandableTarget(world, eyePos, yawMinus, pitchClamped, range, primary)
            && matchesLandableTarget(world, eyePos, yawPlus, pitchClamped, range, primary)
            && matchesLandableTarget(world, eyePos, yaw, pitchMinus, range, primary)
            && matchesLandableTarget(world, eyePos, yaw, pitchPlus, range, primary)
            && matchesLandableTarget(world, eyePos, yawMinus, pitchMinus, range, primary)
            && matchesLandableTarget(world, eyePos, yawMinus, pitchPlus, range, primary)
            && matchesLandableTarget(world, eyePos, yawPlus, pitchMinus, range, primary)
            && matchesLandableTarget(world, eyePos, yawPlus, pitchPlus, range, primary);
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
            && hit.landable()
            && hit.targetX() == expected.targetX()
            && hit.targetY() == expected.targetY()
            && hit.targetZ() == expected.targetZ();
    }

    private static SingleEtherwarpHit traceSingleEtherwarpRay(
        HyperlaneWorldState world,
        Vec3 eyePos,
        float yaw,
        float pitch,
        double range
    ) {
        Vec3 dir = directionFromYawPitch(yaw, pitch);
        double len = dir.length();
        if (len < 1.0E-9) {
            return null;
        }
        DdaCursor cursor = new DdaCursor(eyePos, dir.x / len, dir.y / len, dir.z / len);
        double maxRange = Math.min(range, 256.0);
        int maxIterations = (int) Math.ceil(maxRange * 3.0) + 8;

        for (int iter = 0; iter < maxIterations && cursor.t <= maxRange; iter++) {
            if (!world.isChunkLoaded(cursor.vx >> 4, cursor.vz >> 4)) {
                return new SingleEtherwarpHit(cursor.vx, cursor.vy, cursor.vz, false);
            }
            HyperlaneBlockEntry entry = world.getBlockEntryAt(cursor.vx, cursor.vy, cursor.vz);
            if ((entry.flags & HyperlaneBlockEntry.FLAG_PASSABLE_DECORATION) == 0) {
                int targetY = ((entry.flags & HyperlaneBlockEntry.FLAG_TALL_BARRIER) != 0) ? (cursor.vy + 1) : cursor.vy;
                boolean landable = checkEtherwarpSpaceAbove(world, cursor.vx, targetY, cursor.vz);
                return new SingleEtherwarpHit(cursor.vx, targetY, cursor.vz, landable);
            }
            cursor.advanceNextVoxel();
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
        int totalSteps = Math.clamp(distanceBlocks, 0, 256) * 100;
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
                return resolveAotvLanding(world, startX, startY, startZ, dir, headExtra, step - 1, totalSteps);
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
            double distScale = candidateBlockDist > 0 ? candidateBlockDist : (completedSteps * 0.01);
            double candX = startX + dir.x * distScale;
            double candY = startY + dir.y * distScale;
            double candZ = startZ + dir.z * distScale;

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
        double primaryFeetY = emptyBelow ? (by - 1.0) : (double) by;

        Vec3 primarySnap = trySnapAtFeetY(world, bx, bz, primaryFeetY);
        if (primarySnap != null) {
            return primarySnap;
        }
        return emptyBelow ? trySnapAtFeetY(world, bx, bz, by) : null;
    }

    private static Vec3 trySnapAtFeetY(HyperlaneWorldState world, int bx, int bz, double feetY) {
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
        if (!world.isChunkLoaded(bx >> 4, bz >> 4) || world.isEntityBlocked(bx, by, bz)) {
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
            if (lx > box.minX && lx < box.maxX && ly > box.minY && ly < box.maxY && lz > box.minZ && lz < box.maxZ) {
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
            return new byte[]{0};
        }
        return new HyperlaneBinaryCodec.Writer(26)
            .writeU8(1)
            .writeVec3(landing.getFeet())
            .writeBool(landing.isFull())
            .toByteArray();
    }

    public static byte[] serializeEtherwarpResponse(EtherwarpStop stop) {
        if (stop == null) {
            return new byte[]{0};
        }
        return new HyperlaneBinaryCodec.Writer(15)
            .writeU8(1)
            .writeBlockPos(stop.getTarget())
            .writeBool(stop.isLandable())
            .writeBool(stop.isSteady())
            .toByteArray();
    }
}
