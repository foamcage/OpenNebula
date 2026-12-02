package zip.nebula.client.feature.slayer.bloodfiend;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.feature.rift.vampire.VampireSlayerAutoImpelFeature;
import zip.nebula.client.feature.slayer.core.SlayerHazardDistanceMap;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.entity.SkullTextureResolver;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class BloodfiendArenaPositioner {
    private static final Direction[] CARDINAL_DIRECTIONS = new Direction[]{
        Direction.NORTH,
        Direction.SOUTH,
        Direction.EAST,
        Direction.WEST
    };

    private final BlockPos[] topBlocks = new BlockPos[3];
    private final double[] topDistancesSq = new double[3];
    private final MutableBlockPos voidCheckScratch = new MutableBlockPos();
    private final Map<Long, Boolean> mobNearVoidCache = new HashMap<>();
    private final ArrayList<Vec3> failedSpringSpots = new ArrayList<>();
    private final CooldownTimer springSearchCooldown = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));

    private Vec3 activeWalkTarget;
    private boolean walkFailed;
    private int trackedSpringId = -1;
    private Vec3 cachedSpringStandPos;

    public void clearWorldCaches(SlayerHazardDistanceMap hazardDistanceMap) {
        this.mobNearVoidCache.clear();
        hazardDistanceMap.clearState();
    }

    public void resetBossPositioning() {
        this.stopMechanicWalk();
        this.trackedSpringId = -1;
        this.cachedSpringStandPos = null;
        this.failedSpringSpots.clear();
    }

    public void clearActiveWalkRefOnly() {
        this.activeWalkTarget = null;
    }

    public void stopMechanicWalk() {
        if (this.activeWalkTarget != null) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        this.activeWalkTarget = null;
        this.walkFailed = false;
    }

    public void walkToSpot(Vec3 target, double tolerance, String macroName) {
        if (MinecraftAccessor.getPlayer().position().distanceTo(target) <= tolerance) {
            this.stopMechanicWalk();
            return;
        }
        if (Objects.equals(this.activeWalkTarget, target) && (PathfindingEngine.INSTANCE.hasPathfindingEngine() || this.walkFailed)) {
            return;
        }

        this.activeWalkTarget = target;
        this.walkFailed = false;
        SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(target);
        WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.NEVER, false, true);
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            null,
            new PathfindingEngine.Settings(
                reason -> onMechanicWalkFailed(target, macroName),
                tolerance,
                walkSettings
            ),
            null,
            10,
            null
        );
    }

    private Unit onMechanicWalkFailed(Vec3 target, String macroName) {
        if (Objects.equals(this.activeWalkTarget, target)) {
            this.walkFailed = true;
            NebulaChatLogger.processTextSecondary(macroName, "No safe path to Bloodfiend mechanic.");
        }
        return Unit.INSTANCE;
    }

    public double expandSafeRadius(double baseRadius) {
        return baseRadius + 0.3 + 0.2;
    }

    public boolean isOutsideSafeRadius(double x, double z, Vec3 center, double baseRadius) {
        double dx = x - center.x;
        double dz = z - center.z;
        double safeRadius = expandSafeRadius(baseRadius);
        return dx * dx + dz * dz >= safeRadius * safeRadius;
    }

    public boolean isNearVoid(BlockPos pos, int checkDistance) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return true;
        }
        for (Direction dir : CARDINAL_DIRECTIONS) {
            for (int step = 1; step <= checkDistance; step++) {
                if (!hasGroundColumnBelow(level, pos.getX() + dir.getStepX() * step, pos.getY(), pos.getZ() + dir.getStepZ() * step)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasGroundColumnBelow(ClientLevel level, int x, int baseY, int z) {
        for (int dy = 0; dy > -6; dy--) {
            this.voidCheckScratch.set(x, baseY + dy, z);
            if (!level.getBlockState(this.voidCheckScratch).isAir()) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidBloodfiendMob(LivingEntity candidate) {
        if (candidate.distanceTo(MinecraftAccessor.getPlayer()) > 64.0
            || !SkullTextureResolver.INSTANCE.canHandleEntityPrimary(candidate)
            || SkullTextureResolver.INSTANCE.canHandleEntityFallback(candidate)) {
            return false;
        }
        long key = candidate.blockPosition().asLong();
        Boolean nearVoid = this.mobNearVoidCache.get(key);
        if (nearVoid == null) {
            nearVoid = isNearVoid(candidate.blockPosition(), 10);
            this.mobNearVoidCache.put(key, nearVoid);
        }
        return !nearVoid;
    }

    public Vec3 findSafeStandableVec(Vec3 hazardCenter, double minRadius, Vec3 preferredOrigin) {
        BlockPos block = findSafeStandableBlock(hazardCenter, minRadius, preferredOrigin);
        if (block == null && preferredOrigin != null) {
            block = findSafeStandableBlock(hazardCenter, minRadius, null);
        }
        if (block == null) {
            return null;
        }
        Vec3 topCenter = WorldUtils.topCenterOf(block);
        return topCenter != null ? MobHeadTextureUtil.transformVec(topCenter) : null;
    }

    public BlockPos findSafeStandableBlock(Vec3 hazardCenter, double minRadius, Vec3 preferredOrigin) {
        Vec3 origin = preferredOrigin != null ? preferredOrigin : MinecraftAccessor.getPlayer().position();
        BlockPos playerBlock = MinecraftAccessor.getPlayer().blockPosition();
        KotlinReflectBridge.ArraysKt_fill$default(this.topBlocks, null, 0, 0, 6, null);
        KotlinReflectBridge.ArraysKt_fill$default_5(this.topDistancesSq, Double.POSITIVE_INFINITY, 0, 0, 6, null);

        MutableBlockPos cursor = new MutableBlockPos();
        for (int dx = -8; dx < 9; dx++) {
            for (int dz = -8; dz < 9; dz++) {
                double centerX = (double) (playerBlock.getX() + dx) + 0.5;
                double centerZ = (double) (playerBlock.getZ() + dz) + 0.5;
                if (!isOutsideSafeRadius(centerX, centerZ, hazardCenter, minRadius)) {
                    continue;
                }
                scanColumnForTopCandidates(playerBlock, dx, dz, centerX, centerZ, origin, cursor);
            }
        }

        Vec3 snappedStart = PathGeometryHelper.INSTANCE.getSnappedStartPos();
        for (BlockPos candidate : this.topBlocks) {
            if (candidate == null) {
                break;
            }
            if (hasShortWalkRoute(snappedStart, MobHeadTextureUtil.transformVec(WorldUtils.topCenterOf(candidate)))) {
                return candidate;
            }
        }
        return null;
    }

    private void scanColumnForTopCandidates(
        BlockPos playerBlock,
        int dx,
        int dz,
        double centerX,
        double centerZ,
        Vec3 origin,
        MutableBlockPos cursor
    ) {
        for (int dy = -2; dy < 3; dy++) {
            cursor.set(playerBlock.getX() + dx, playerBlock.getY() + dy - 1, playerBlock.getZ() + dz);
            double distSq = origin.distanceToSqr(centerX, (double) cursor.getY() + 1.0, centerZ);
            if (distSq < this.topDistancesSq[2]
                && PlayerSpatialUtil.isStandableBlock(cursor)
                && !isNearVoid(cursor, 1)) {
                insertCandidateBlock(cursor.immutable(), distSq);
            }
        }
    }

    private void insertCandidateBlock(BlockPos pos, double distSq) {
        for (int slot = 0; slot < 3; slot++) {
            if (distSq < this.topDistancesSq[slot]) {
                for (int shift = 2; shift >= slot + 1; shift--) {
                    this.topBlocks[shift] = this.topBlocks[shift - 1];
                    this.topDistancesSq[shift] = this.topDistancesSq[shift - 1];
                }
                this.topBlocks[slot] = pos;
                this.topDistancesSq[slot] = distSq;
                return;
            }
        }
    }

    public Vec3 resolveKillerSpringStandPos(ArmorStand killerSpring, String macroName) {
        boolean isNewSpring = this.trackedSpringId != killerSpring.getId();
        if (isNewSpring) {
            this.trackedSpringId = killerSpring.getId();
            this.cachedSpringStandPos = null;
            this.failedSpringSpots.clear();
        }

        Vec3 previousSpot = this.cachedSpringStandPos;
        if (previousSpot != null && isSpringSpotExhausted(previousSpot)) {
            NebulaChatLogger.logText(macroName, "Killer Spring can't be hit or reached from " + previousSpot + ", picking another spot");
            this.failedSpringSpots.add(previousSpot);
            this.cachedSpringStandPos = null;
        }

        boolean shouldSearch = this.cachedSpringStandPos == null
            && (isNewSpring
                || previousSpot != null
                || CooldownTimer.hasElapsedWithDefaults(this.springSearchCooldown, false, 1, null));
        if (shouldSearch) {
            this.springSearchCooldown.reset();
            this.cachedSpringStandPos = findReachableSpringSpot(killerSpring);
            Object displaySpot = this.cachedSpringStandPos != null ? this.cachedSpringStandPos : "none";
            NebulaChatLogger.logText(macroName, "Killer Spring stand: " + displaySpot);
            if (this.cachedSpringStandPos == null && isNewSpring) {
                NebulaChatLogger.processTextSecondary(macroName, "No reachable spot with a clear line to the Killer Spring.");
            }
        }
        return this.cachedSpringStandPos;
    }

    private boolean isSpringSpotExhausted(Vec3 spot) {
        return MinecraftAccessor.getPlayer().position().distanceTo(spot) <= 0.2
            || (this.walkFailed && Objects.equals(this.activeWalkTarget, spot));
    }

    private Vec3 findReachableSpringSpot(ArmorStand killerSpring) {
        ClientLevel level = MinecraftAccessor.getLevel();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 playerPos = player.position();
        double standingEyeHeight = player.getEyeHeight(Pose.STANDING);
        BlockPos springBlock = killerSpring.blockPosition();
        List<Vec3> candidates = new ArrayList<>();

        for (int dx = -3; dx < 4; dx++) {
            for (int dz = -3; dz < 4; dz++) {
                collectSpringColumnSpots(level, springBlock, dx, dz, standingEyeHeight, killerSpring, candidates);
            }
        }

        if (candidates.size() > 1) {
            CollectionsKt.sortWith(
                candidates,
                (first, second) -> ComparisonsKt.compareValues(first.distanceToSqr(playerPos), second.distanceToSqr(playerPos))
            );
        }

        Vec3 snappedStart = PathGeometryHelper.INSTANCE.getSnappedStartPos();
        int limit = Math.min(candidates.size(), 4);
        for (int i = 0; i < limit; i++) {
            Vec3 candidate = candidates.get(i);
            if (hasShortWalkRoute(snappedStart, candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private void collectSpringColumnSpots(
        ClientLevel level,
        BlockPos springBlock,
        int dx,
        int dz,
        double standingEyeHeight,
        ArmorStand killerSpring,
        List<Vec3> candidates
    ) {
        for (int dy = -4; dy < 3; dy++) {
            BlockPos pos = springBlock.offset(dx, dy, dz);
            VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
            if (shape.isEmpty()) {
                continue;
            }
            Vec3 surfacePos = new Vec3(
                (double) pos.getX() + 0.5,
                (double) pos.getY() + shape.max(Axis.Y),
                (double) pos.getZ() + 0.5
            );
            if (isValidSpringStandCandidate(pos, surfacePos, standingEyeHeight, killerSpring)) {
                candidates.add(surfacePos);
            }
        }
    }

    private boolean isValidSpringStandCandidate(BlockPos blockPos, Vec3 surfacePos, double eyeHeight, ArmorStand killerSpring) {
        return !this.failedSpringSpots.contains(surfacePos)
            && PathGeometryHelper.INSTANCE.hasStandingClearance(surfacePos)
            && !isNearVoid(blockPos, 1)
            && VampireSlayerAutoImpelFeature.INSTANCE.computePosition(surfacePos.add(0.0, eyeHeight, 0.0), killerSpring, 2.5);
    }

    public static boolean hasShortWalkRoute(Vec3 start, Vec3 goal) {
        return PathfindingEngine.resolveWalkRoute(
            PathfindingEngine.INSTANCE,
            start,
            goal,
            DurationKt.toDuration(25, DurationUnit.MILLISECONDS),
            null,
            null,
            false,
            false,
            88,
            null
        ) != null;
    }
}
