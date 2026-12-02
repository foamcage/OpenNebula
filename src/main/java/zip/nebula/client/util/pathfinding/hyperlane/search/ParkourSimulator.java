package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneBlockEntry;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;

public final class ParkourSimulator {
    private static final double PLAYER_HALF_WIDTH = 0.3;
    private static final double PLAYER_HEIGHT = 1.8;
    private static final int MAX_AIR_TICKS = 22;

    private static final int[][] CANDIDATE_OFFSETS = buildCandidateOffsets();

    public record EvaluatedJump(
        BlockPos landingBlock,
        SurfaceInfo landingSurface,
        ParkourJump jump,
        float totalCost
    ) {
    }

    private record GapHazard(float drop, boolean lava) {
    }

    private record SimConfig(
        Vec3 takeoff,
        BlockPos targetBlock,
        double targetTopY,
        float initialYaw,
        float launchSpeed,
        float vSprint,
        float jumpVel,
        float gravity,
        int lift,
        int holdTicks,
        int turnAt,
        float turnDeg,
        List<SpatialRegion> avoidRegions,
        HyperlaneWorldState world
    ) {
    }

    private record SimOutcome(
        Vec3 takeoffPos,
        Vec3 landingPos,
        float initialYaw,
        int lift,
        int hold,
        int airTicks,
        float margin,
        boolean hitHead,
        float minClearance,
        int turnAt,
        float turnDeg
    ) {
    }

    private static final class AirSimState {
        double x;
        double y;
        double z;
        double vx;
        double vy;
        double vz;
        final double airAccelBase;
        boolean hitHead;
        float minClearance = 0.35F;

        AirSimState(SimConfig cfg) {
            this.x = cfg.takeoff().x;
            this.y = cfg.takeoff().y;
            this.z = cfg.takeoff().z;
            double yawRad = Math.toRadians(cfg.initialYaw());
            double sinYaw = -Math.sin(yawRad);
            double cosYaw = Math.cos(yawRad);
            double speedScale = Math.max(0.5, cfg.vSprint() / 0.28061674);
            double jumpBoostHoriz = 0.2 * Math.min(1.35, speedScale);
            this.vx = sinYaw * (cfg.launchSpeed() * 0.78 + jumpBoostHoriz);
            this.vz = cosYaw * (cfg.launchSpeed() * 0.78 + jumpBoostHoriz);
            this.vy = cfg.jumpVel();
            this.airAccelBase = 0.026 * speedScale;
        }
    }

    private ParkourSimulator() {
    }

    private static int[][] buildCandidateOffsets() {
        List<int[]> list = new ArrayList<>(80);
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq >= 4 && distSq <= 29) {
                    list.add(new int[]{dx, dz});
                }
            }
        }
        list.sort((a, b) -> Integer.compare(a[0] * a[0] + a[1] * a[1], b[0] * b[0] + b[1] * b[1]));
        return list.toArray(new int[0][]);
    }

    public static List<EvaluatedJump> expandParkourJumps(
        BlockPos fromBlock,
        Vec3 fromFeet,
        Vec3 approachDir,
        WalkCosts costs,
        List<SpatialRegion> avoidRegions,
        HyperlaneWorldState world
    ) {
        if (!costs.isParkour() || world.getTuningFloat("parkour.enabled", 1.0F) <= 0.5F) {
            return List.of();
        }
        HyperlaneBlockEntry fromEntry = world.getBlockEntryAt(fromBlock);
        if (fromEntry.isLiquid() || fromEntry.isClimbable()) {
            return List.of();
        }
        boolean ceilingRightAbove = !world.isPassableBody(fromFeet.x, fromFeet.y + 0.42, fromFeet.z, 0.6, PLAYER_HEIGHT);
        float vSprint = resolveSprintSpeed(costs);
        float jumpVel = costs.getJumpVelocity() > 0.05F ? costs.getJumpVelocity() : 0.42F;
        float gravity = costs.gravity > 0.005F ? costs.gravity : 0.08F;

        List<EvaluatedJump> results = new ArrayList<>(8);
        for (int[] off : CANDIDATE_OFFSETS) {
            EvaluatedJump sim = evaluateJumpOffset(
                fromBlock,
                fromFeet,
                off[0],
                off[1],
                approachDir,
                ceilingRightAbove,
                vSprint,
                jumpVel,
                gravity,
                costs,
                avoidRegions,
                world
            );
            if (sim != null) {
                results.add(sim);
            }
        }
        return results;
    }

    private static EvaluatedJump evaluateJumpOffset(
        BlockPos fromBlock,
        Vec3 fromFeet,
        int dx,
        int dz,
        Vec3 approachDir,
        boolean ceilingRightAbove,
        float vSprint,
        float jumpVel,
        float gravity,
        WalkCosts costs,
        List<SpatialRegion> avoidRegions,
        HyperlaneWorldState world
    ) {
        int stepX = fromBlock.getX() + Integer.signum(dx);
        int stepZ = fromBlock.getZ() + Integer.signum(dz);
        if (!hasGapBetween(fromBlock, fromFeet.y, stepX, stepZ, dx, dz, world)) {
            return null;
        }
        SurfaceInfo targetSurface = findLandingSurface(
            fromBlock.getX() + dx,
            (int) Math.floor(fromFeet.y),
            fromBlock.getZ() + dz,
            world
        );
        if (targetSurface == null) {
            return null;
        }

        BlockPos toBlock = targetSurface.getBlock();
        Vec3 toFeet = targetSurface.getFeet();
        double rise = toFeet.y - fromFeet.y;
        if (rise > Math.max(1.35, costs.getJumpHeight() + 0.15) || rise < -4.5) {
            return null;
        }

        HyperlaneBlockEntry landEntry = world.getBlockEntryAt(toBlock);
        if (landEntry.isLiquid() || landEntry.isHazard() || landEntry.isDamageHazard()) {
            return null;
        }
        if (SearchModels.isExcludedPoint(avoidRegions, toFeet)
            || !world.isPassableBody(toFeet.x, toFeet.y + 0.02, toFeet.z, 0.6, PLAYER_HEIGHT)) {
            return null;
        }
        if (Math.hypot(dx, dz) > vSprint * 16.0 + 1.8 - rise * 0.65) {
            return null;
        }

        return simulateBestJump(
            fromBlock,
            fromFeet,
            toBlock,
            targetSurface,
            landEntry,
            approachDir,
            ceilingRightAbove,
            vSprint,
            jumpVel,
            gravity,
            avoidRegions,
            world
        );
    }

    private static boolean hasGapBetween(
        BlockPos fromBlock,
        double fromY,
        int firstX,
        int firstZ,
        int totalDx,
        int totalDz,
        HyperlaneWorldState world
    ) {
        int steps = Math.max(Math.abs(totalDx), Math.abs(totalDz));
        int floorY = (int) Math.floor(fromY);
        for (int s = 1; s < steps; s++) {
            int cx = fromBlock.getX() + (int) Math.round((double) (totalDx * s) / steps);
            int cz = fromBlock.getZ() + (int) Math.round((double) (totalDz * s) / steps);
            SurfaceInfo mid = world.querySurfaceAtBlock(cx, floorY, cz);
            if (mid == null || mid.getTop() < fromY - 0.65) {
                return true;
            }
            HyperlaneBlockEntry e = world.getBlockEntryAt(mid.getBlock());
            if (e.isLiquid() || e.isHazard() || e.isDamageHazard()) {
                return true;
            }
        }
        SurfaceInfo adj = world.querySurfaceAtBlock(firstX, floorY, firstZ);
        return adj == null || adj.getTop() < fromY - 0.65;
    }

    private static SurfaceInfo findLandingSurface(int x, int baseY, int z, HyperlaneWorldState world) {
        int[] dyOrder = new int[]{0, 1, -1, -2, 2, -3, -4};
        for (int dy : dyOrder) {
            SurfaceInfo s = world.querySurfaceAtBlock(x, baseY + dy, z);
            if (s != null && s.getBlock().getX() == x && s.getBlock().getZ() == z) {
                double actualDy = s.getFeet().y - baseY;
                if (actualDy >= -4.5 && actualDy <= 2.25) {
                    return s;
                }
            }
        }
        return null;
    }

    private static EvaluatedJump simulateBestJump(
        BlockPos fromBlock,
        Vec3 fromFeet,
        BlockPos toBlock,
        SurfaceInfo toSurface,
        HyperlaneBlockEntry landEntry,
        Vec3 approachDir,
        boolean ceilingAboveTakeoff,
        float vSprint,
        float jumpVel,
        float gravity,
        List<SpatialRegion> avoidRegions,
        HyperlaneWorldState world
    ) {
        Vec3 toCenter = toSurface.getFeet();
        double dirX = toCenter.x - fromFeet.x;
        double dirZ = toCenter.z - fromFeet.z;
        double horizLen = Math.hypot(dirX, dirZ);
        if (horizLen < 1.1) {
            return null;
        }
        double ux = dirX / horizLen;
        double uz = dirZ / horizLen;
        float baseYaw = SearchModels.wrapDegrees((float) (-Math.toDegrees(Math.atan2(ux, uz))));
        float runway = measureRunway(fromFeet, ux, uz, world);
        float launchSpeed = computeLaunchSpeed(vSprint, runway, approachDir, ux, uz);
        Vec3 takeoffFeet = resolveTakeoffPoint(fromBlock, fromFeet, ux, uz, ceilingAboveTakeoff, world);
        boolean backBlocked = isBackOfLandingBlocked(toBlock, toCenter, ux, uz, world);

        SimOutcome best = findBestStraightOutcome(
            fromFeet, takeoffFeet, ux, uz, toBlock, toCenter.y, baseYaw, launchSpeed,
            vSprint, jumpVel, gravity, ceilingAboveTakeoff, backBlocked, avoidRegions, world
        );
        if (best == null && horizLen <= 4.5) {
            best = findBestNeoOutcome(
                takeoffFeet, toBlock, toCenter.y, baseYaw, launchSpeed,
                vSprint, jumpVel, gravity, avoidRegions, world
            );
        }
        if (best == null) {
            return null;
        }
        return buildEvaluatedJump(
            fromFeet, toBlock, toSurface, landEntry, best, runway, launchSpeed,
            ceilingAboveTakeoff, backBlocked, approachDir, ux, uz, world
        );
    }

    private static EvaluatedJump buildEvaluatedJump(
        Vec3 fromFeet,
        BlockPos toBlock,
        SurfaceInfo toSurface,
        HyperlaneBlockEntry landEntry,
        SimOutcome best,
        float runway,
        float launchSpeed,
        boolean ceilingAboveTakeoff,
        boolean backBlocked,
        Vec3 approachDir,
        double ux,
        double uz,
        HyperlaneWorldState world
    ) {
        Vec3 toCenter = toSurface.getFeet();
        GapHazard gapHazard = inspectGapFloor(fromFeet, toCenter, world);
        boolean narrowLanding = landEntry.isFenceOrWall() || !landEntry.hasFullTopFace();
        boolean stops = backBlocked || best.hold() < 0xFFFF;
        boolean tight = best.hitHead() || ceilingAboveTakeoff || best.minClearance() < 0.08F;
        int resolvedHold = best.hold() >= MAX_AIR_TICKS ? Integer.MAX_VALUE : best.hold();

        ParkourJump jump = new ParkourJump(
            0,
            best.takeoffPos(),
            best.landingPos(),
            best.initialYaw(),
            runway,
            launchSpeed,
            resolvedHold,
            best.lift(),
            best.airTicks(),
            best.margin(),
            tight,
            narrowLanding,
            stops,
            gapHazard.lava(),
            gapHazard.drop(),
            best.turnAt(),
            best.turnDeg(),
            1
        );
        float cost = priceParkourJump(jump, fromFeet.y, toCenter.y, approachDir, ux, uz, world);
        return new EvaluatedJump(toBlock, toSurface, jump, cost);
    }

    private static Vec3 resolveTakeoffPoint(
        BlockPos fromBlock,
        Vec3 fromFeet,
        double ux,
        double uz,
        boolean ceilingAboveTakeoff,
        HyperlaneWorldState world
    ) {
        double edgeShift = ceilingAboveTakeoff ? 0.34 : 0.24;
        Vec3 takeoff = new Vec3(
            clampToBlock(fromBlock.getX(), fromFeet.x + ux * edgeShift),
            fromFeet.y,
            clampToBlock(fromBlock.getZ(), fromFeet.z + uz * edgeShift)
        );
        return world.isPassableBody(takeoff.x, takeoff.y + 0.02, takeoff.z, 0.6, PLAYER_HEIGHT) ? takeoff : fromFeet;
    }

    private static boolean isBackOfLandingBlocked(
        BlockPos toBlock,
        Vec3 toCenter,
        double ux,
        double uz,
        HyperlaneWorldState world
    ) {
        if (!world.isPassableBody(toCenter.x + ux * 0.85, toCenter.y + 0.05, toCenter.z + uz * 0.85, 0.6, PLAYER_HEIGHT)) {
            return true;
        }
        int behindX = toBlock.getX() + (int) Math.round(ux);
        int behindZ = toBlock.getZ() + (int) Math.round(uz);
        return world.querySurfaceAtBlock(behindX, toBlock.getY(), behindZ) == null;
    }

    private static SimOutcome findBestStraightOutcome(
        Vec3 fromFeet,
        Vec3 takeoffFeet,
        double ux,
        double uz,
        BlockPos toBlock,
        double targetTopY,
        float baseYaw,
        float launchSpeed,
        float vSprint,
        float jumpVel,
        float gravity,
        boolean ceilingAboveTakeoff,
        boolean backBlocked,
        List<SpatialRegion> avoidRegions,
        HyperlaneWorldState world
    ) {
        int[] liftOptions = ceilingAboveTakeoff ? new int[]{0} : new int[]{0, 1};
        int[] holdModes = backBlocked ? new int[]{0xFFFF, 6, 4} : new int[]{0xFFFF, 8};
        SimOutcome best = null;

        for (int lift : liftOptions) {
            Vec3 actualTakeoff = lift == 0
                ? takeoffFeet
                : new Vec3(fromFeet.x + ux * 0.05, fromFeet.y, fromFeet.z + uz * 0.05);
            for (int holdCap : holdModes) {
                SimOutcome out = runAirSimulation(new SimConfig(
                    actualTakeoff, toBlock, targetTopY, baseYaw, launchSpeed,
                    vSprint, jumpVel, gravity, lift, holdCap, -1, 0.0F, avoidRegions, world
                ));
                if (out != null && (best == null || out.margin() > best.margin())) {
                    best = out;
                }
            }
        }
        return best;
    }

    private static SimOutcome findBestNeoOutcome(
        Vec3 takeoffFeet,
        BlockPos toBlock,
        double targetTopY,
        float baseYaw,
        float launchSpeed,
        float vSprint,
        float jumpVel,
        float gravity,
        List<SpatialRegion> avoidRegions,
        HyperlaneWorldState world
    ) {
        SimOutcome best = null;
        float[] neoOffsets = new float[]{28.0F, -28.0F};
        for (float offsetDeg : neoOffsets) {
            float startYaw = SearchModels.wrapDegrees(baseYaw + offsetDeg);
            SimOutcome neo = runAirSimulation(new SimConfig(
                takeoffFeet, toBlock, targetTopY, startYaw, launchSpeed,
                vSprint, jumpVel, gravity, 0, 0xFFFF, 3, -offsetDeg * 1.45F, avoidRegions, world
            ));
            if (neo != null && (best == null || neo.margin() > best.margin())) {
                best = neo;
            }
        }
        return best;
    }

    private static SimOutcome runAirSimulation(SimConfig cfg) {
        AirSimState st = new AirSimState(cfg);
        for (int tick = 1; tick <= MAX_AIR_TICKS; tick++) {
            double nextY = st.y + st.vy;
            if (cfg.world().intersectsCollision(playerBox(st.x, nextY, st.z))) {
                if (st.vy <= 0.0) {
                    if (Math.abs(st.y - cfg.targetTopY()) <= 0.65) {
                        return tryBuildLandingOutcome(cfg, st, tick, true);
                    }
                    return null;
                }
                st.hitHead = true;
                st.vy = 0.0;
                nextY = st.y;
            }
            st.y = nextY;
            stepHorizontalAndPhysics(cfg, st, tick);

            if (SearchModels.isExcludedPoint(cfg.avoidRegions(), new Vec3(st.x, st.y, st.z))) {
                return null;
            }
            if (st.vy <= 0.0 && st.y <= cfg.targetTopY() + 0.22 && st.y >= cfg.targetTopY() - 0.45) {
                SimOutcome touchdown = tryBuildLandingOutcome(cfg, st, tick, false);
                if (touchdown != null) {
                    return touchdown;
                }
            }
            if (st.y < cfg.targetTopY() - 1.25) {
                return null;
            }
            applyTickDragAndInput(cfg, st, tick);
        }
        return null;
    }

    private static void stepHorizontalAndPhysics(SimConfig cfg, AirSimState st, int tick) {
        double nextX = st.x + st.vx;
        if (cfg.world().intersectsCollision(playerBox(nextX, st.y + 0.01, st.z))) {
            st.vx = 0.0;
            st.minClearance = 0.02F;
        } else {
            st.x = nextX;
        }

        double nextZ = st.z + st.vz;
        if (cfg.world().intersectsCollision(playerBox(st.x, st.y + 0.01, nextZ))) {
            st.vz = 0.0;
            st.minClearance = 0.02F;
        } else {
            st.z = nextZ;
        }
    }

    private static void applyTickDragAndInput(SimConfig cfg, AirSimState st, int tick) {
        st.vy = (st.vy - cfg.gravity()) * 0.98;
        st.vx *= 0.91;
        st.vz *= 0.91;
        if (tick < cfg.holdTicks()) {
            float activeYaw = cfg.turnAt() >= 0 && tick >= cfg.turnAt()
                ? cfg.initialYaw() + cfg.turnDeg()
                : cfg.initialYaw();
            double rad = Math.toRadians(activeYaw);
            st.vx += -Math.sin(rad) * st.airAccelBase * 0.98;
            st.vz += Math.cos(rad) * st.airAccelBase * 0.98;
        }
    }

    private static SimOutcome tryBuildLandingOutcome(
        SimConfig cfg,
        AirSimState st,
        int tick,
        boolean checkAvoidOnLanding
    ) {
        BlockPos targetBlock = cfg.targetBlock();
        if (!isOverLandingFootprint(st.x, st.z, targetBlock)) {
            return null;
        }
        Vec3 landPos = new Vec3(
            Math.clamp(st.x, targetBlock.getX() + 0.06, targetBlock.getX() + 0.94),
            cfg.targetTopY(),
            Math.clamp(st.z, targetBlock.getZ() + 0.06, targetBlock.getZ() + 0.94)
        );
        if (!cfg.world().isPassableBody(landPos.x, landPos.y + 0.02, landPos.z, 0.6, PLAYER_HEIGHT)) {
            return null;
        }
        if (checkAvoidOnLanding && SearchModels.isExcludedPoint(cfg.avoidRegions(), landPos)) {
            return null;
        }
        return new SimOutcome(
            cfg.takeoff(),
            landPos,
            cfg.initialYaw(),
            cfg.lift(),
            cfg.holdTicks(),
            tick,
            computeLandingMargin(landPos.x, landPos.z, targetBlock),
            st.hitHead,
            st.minClearance,
            cfg.turnAt(),
            cfg.turnDeg()
        );
    }

    private static float priceParkourJump(
        ParkourJump jump,
        double fromY,
        double toY,
        Vec3 approachDir,
        double ux,
        double uz,
        HyperlaneWorldState world
    ) {
        float cost = world.getTuningFloat("parkour.base", 1.5F) + jump.getAirTicks() * 0.32F;
        float marginRoom = world.getTuningFloat("parkour.margin_room", 0.3F);
        if (marginRoom > 1.0E-4F && jump.getMargin() < marginRoom) {
            float deficit = (marginRoom - jump.getMargin()) / marginRoom;
            cost += world.getTuningFloat("parkour.margin", 8.0F) * deficit * deficit;
        }
        if (jump.isTight()) {
            cost += world.getTuningFloat("parkour.tight", 6.0F);
        }
        if (jump.isNarrow()) {
            cost += world.getTuningFloat("parkour.narrow", 12.0F);
        }
        if (jump.getTurnAt() >= 0) {
            cost += world.getTuningFloat("parkour.neo", 30.0F);
        }
        if (jump.isStops()) {
            cost += world.getTuningFloat("parkour.settle", 4.0F);
        }
        if (approachDir != null && jump.getRunway() < 1.1F) {
            double dot = approachDir.x * ux + approachDir.z * uz;
            if (dot < 0.5) {
                cost += (float) ((0.5 - dot) * 0.5 * world.getTuningFloat("parkour.momentum", 30.0F));
            }
        }
        double fall = Math.max(0.0, fromY - toY);
        if (fall > 0.5) {
            cost += (float) (fall * world.getTuningFloat("parkour.fall", 1.0F));
        }
        return Math.max(1.0F, cost + computeMissHazardPenalty(jump, world));
    }

    private static float computeMissHazardPenalty(ParkourJump jump, HyperlaneWorldState world) {
        float missShare = world.getTuningFloat("parkour.miss_share", 0.15F);
        if (Float.isInfinite(jump.drop)) {
            return missShare * world.getTuningFloat("parkour.void", 60.0F);
        }
        if (jump.lava) {
            return missShare * world.getTuningFloat("parkour.lava", 60.0F);
        }
        if (jump.drop > 3.5F) {
            return missShare * Math.min(24.0F, (jump.drop - 3.0F) * 1.5F);
        }
        return 0.0F;
    }

    private static GapHazard inspectGapFloor(Vec3 fromFeet, Vec3 toFeet, HyperlaneWorldState world) {
        Vec3 mid = fromFeet.lerp(toFeet, 0.5);
        int mx = (int) Math.floor(mid.x);
        int mz = (int) Math.floor(mid.z);
        int startY = (int) Math.floor(Math.min(fromFeet.y, toFeet.y));
        int minScanY = Math.max(-64, startY - 40);

        for (int y = startY; y >= minScanY; y--) {
            HyperlaneBlockEntry entry = world.getBlockEntryAt(mx, y, mz);
            if (entry.isLava()) {
                return new GapHazard((float) Math.max(0.0, startY - y), true);
            }
            if (entry.isWater()) {
                return new GapHazard((float) Math.max(0.0, startY - (y + 1)), false);
            }
            if (!entry.isAir() && entry.getTopHeight() > 0.0) {
                double top = y + entry.getTopHeight();
                return new GapHazard((float) Math.max(0.0, Math.min(fromFeet.y, toFeet.y) - top), false);
            }
        }
        return new GapHazard(Float.POSITIVE_INFINITY, false);
    }

    private static float measureRunway(Vec3 fromFeet, double ux, double uz, HyperlaneWorldState world) {
        float runway = 0.55F;
        for (int step = 1; step <= 4; step++) {
            double dist = step * 0.45;
            double rx = fromFeet.x - ux * dist;
            double rz = fromFeet.z - uz * dist;
            SurfaceInfo back = world.querySurfaceAtPoint(rx, fromFeet.y + 0.5, rz);
            if (back == null
                || Math.abs(back.getFeet().y - fromFeet.y) > 0.55
                || !world.isPassableBody(rx, back.getFeet().y + 0.02, rz, 0.6, PLAYER_HEIGHT)) {
                break;
            }
            runway = 0.55F + (float) dist;
        }
        return runway;
    }

    private static float computeLaunchSpeed(float vSprint, float runway, Vec3 approachDir, double ux, double uz) {
        float ratio = Math.min(1.0F, 0.58F + runway * 0.24F);
        if (approachDir != null) {
            double dot = approachDir.x * ux + approachDir.z * uz;
            if (dot > 0.7) {
                ratio = Math.min(1.0F, ratio + 0.14F);
            } else if (dot < 0.0) {
                ratio = Math.max(0.52F, ratio - 0.12F);
            }
        }
        return vSprint * ratio;
    }

    public static float resolveSprintSpeed(WalkCosts costs) {
        if (costs != null && costs.getSprintSpeed() > 0.02F && Float.isFinite(costs.getSprintSpeed())) {
            return costs.getSprintSpeed();
        }
        return 0.28061674F;
    }

    private static boolean isOverLandingFootprint(double x, double z, BlockPos block) {
        return x + PLAYER_HALF_WIDTH > block.getX() + 0.08
            && x - PLAYER_HALF_WIDTH < block.getX() + 0.92
            && z + PLAYER_HALF_WIDTH > block.getZ() + 0.08
            && z - PLAYER_HALF_WIDTH < block.getZ() + 0.92;
    }

    private static float computeLandingMargin(double x, double z, BlockPos block) {
        double dxEdge = 0.5 - Math.abs(x - (block.getX() + 0.5));
        double dzEdge = 0.5 - Math.abs(z - (block.getZ() + 0.5));
        return (float) Math.max(0.02, Math.min(dxEdge, dzEdge));
    }

    private static AABB playerBox(double feetX, double feetY, double feetZ) {
        return new AABB(
            feetX - PLAYER_HALF_WIDTH,
            feetY,
            feetZ - PLAYER_HALF_WIDTH,
            feetX + PLAYER_HALF_WIDTH,
            feetY + PLAYER_HEIGHT,
            feetZ + PLAYER_HALF_WIDTH
        );
    }

    private static double clampToBlock(int blockCoord, double v) {
        return Math.clamp(v, blockCoord + 0.15, blockCoord + 0.85);
    }
}
