package zip.nebula.client.feature.dungeonsolvers.puzzle.solver;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.dungeonsolvers.puzzle.BlazeSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.DungeonPuzzleType;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowBallisticsSolver;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.BlazeSolverSupport.ShootableBlaze;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class BlazeAutoShooter extends ShortbowEtherwarpSolver {
    private final DungeonRoom room;
    private final List<BlockPos> worldSpots;
    private final boolean isHigherBlaze;
    private BlazeTargetShot activeRoute;

    public BlazeAutoShooter(DungeonRoom room, RoomTransform roomTransform) {
        this.room = room;
        List<BlockPos> localSpots = BlazeSolverSupport.getPlatformSpots(room);
        List<BlockPos> transformed = new ArrayList<>(localSpots.size());
        for (BlockPos localSpot : localSpots) {
            transformed.add(roomTransform.localToWorldPos(localSpot));
        }
        this.worldSpots = transformed;
        this.isHigherBlaze = Objects.equals(room.getData().getName(), DungeonPuzzleType.HIGHER_BLAZE.getLabel());
    }

    @Override
    public void logDebugMessage(String message) {
        BlazeSolverFeature.INSTANCE.onAutoBlazeAborted(message);
    }

    @Override
    public boolean isTargetValid(Object targetKey) {
        Blaze blaze = (Blaze) targetKey;
        return !blaze.isAlive() || blaze.isRemoved() || !MobHeadTextureUtil.matchesEntityAlt(blaze);
    }

    @Override
    public boolean isAutoModeEnabled() {
        return BlazeSolverFeature.INSTANCE.getAutoModeValue() == 0;
    }

    @Override
    public double getAimSpeed() {
        return BlazeSolverFeature.INSTANCE.getRotationMultiplierValue();
    }

    @Override
    public int getSwapDelayMs() {
        return BlazeSolverFeature.INSTANCE.getShotDelayMs();
    }

    @Override
    public int getShootDelayMs() {
        return BlazeSolverFeature.INSTANCE.getRetryDelayMs();
    }

    @Override
    public Object getCurrentTargetKey() {
        List<ShootableBlaze> blazes = BlazeSolverFeature.getItems();
        List<Integer> ids = new ArrayList<>(blazes.size());
        for (ShootableBlaze blaze : blazes) {
            ids.add(blaze.getEntity().getId());
        }
        return ids;
    }

    @Override
    public SolverAction selectNextTarget(Vec3 playerPos, Set excludedTargets) {
        List<ShootableBlaze> remaining = new ArrayList<>();
        for (ShootableBlaze blaze : BlazeSolverFeature.getItems()) {
            if (!excludedTargets.contains(blaze.getEntity())) {
                remaining.add(blaze);
            }
        }
        ShootableBlaze nextBlaze = CollectionsKt.firstOrNull(remaining);
        if (nextBlaze == null) {
            return null;
        }
        BowStats bowStats = this.getHeldBowType();
        if (bowStats == null) {
            return new SolverAction.AbortAction("No shortbow in your hotbar");
        }
        BlockPos standingBlock = BlockPos.containing(playerPos).below();
        Vec3 standingEye = playerPos.add(0.0, 1.62, 0.0);

        SolverAction cachedRouteAction = this.tryFollowCachedRoute(standingBlock, playerPos, standingEye, nextBlaze, remaining, bowStats);
        if (cachedRouteAction != null) {
            return cachedRouteAction;
        }
        if (!this.isBelowHigherBlazeFloor(playerPos)) {
            SolverAction.ShootAction directShot = this.buildShootAction(standingEye, nextBlaze, remaining, bowStats);
            if (directShot != null) {
                return directShot;
            }
        }
        List<BlockPos> plannedPath = this.planSpotPath(standingBlock, playerPos, remaining, bowStats);
        if (plannedPath == null) {
            return new SolverAction.AbortAction("No reachable spot has a clear shot at the next blaze");
        }
        if (plannedPath.isEmpty()) {
            return null;
        }
        this.activeRoute = new BlazeTargetShot(nextBlaze.getEntity(), plannedPath);
        return this.buildEtherwarpAction(plannedPath.get(0), playerPos);
    }

    private SolverAction tryFollowCachedRoute(
        BlockPos standingBlock,
        Vec3 playerPos,
        Vec3 standingEye,
        ShootableBlaze nextBlaze,
        List<ShootableBlaze> remaining,
        BowStats bowStats
    ) {
        if (this.activeRoute == null || this.activeRoute.blaze() != nextBlaze.getEntity()) {
            return null;
        }
        List<BlockPos> remainingSteps = CollectionsKt.drop(
            this.activeRoute.items(),
            this.activeRoute.items().indexOf(standingBlock) + 1
        );
        SolverAction action = remainingSteps.isEmpty()
            ? this.buildShootAction(standingEye, nextBlaze, remaining, bowStats)
            : this.buildEtherwarpAction(remainingSteps.get(0), playerPos);
        if (action == null) {
            this.activeRoute = null;
        }
        return action;
    }

    private List<BlockPos> planSpotPath(BlockPos startBlock, Vec3 playerPos, List<ShootableBlaze> remaining, BowStats bowStats) {
        List<List<ShootableBlaze>> suffixes = new ArrayList<>(remaining.size());
        for (int i = 0; i < remaining.size(); i++) {
            suffixes.add(CollectionsKt.drop(remaining, i));
        }
        return BlazeSolverSupport.bfsBestSpotPath(
            startBlock,
            spot -> this.collectReachableNeighbors(startBlock, playerPos, spot),
            spot -> this.scoreCandidateSpot(suffixes, startBlock, playerPos, bowStats, spot)
        );
    }

    private List<BlockPos> collectReachableNeighbors(BlockPos startBlock, Vec3 playerPos, BlockPos fromSpot) {
        Vec3 eyeOrigin = resolveWarpEyePos(startBlock, playerPos, fromSpot);
        List<BlockPos> reachable = new ArrayList<>();
        for (BlockPos candidate : this.worldSpots) {
            if (!Objects.equals(candidate, fromSpot)
                && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, candidate, eyeOrigin, false, 0.0, 0.0F, 28, null) != null) {
                reachable.add(candidate);
            }
        }
        return reachable;
    }

    private int scoreCandidateSpot(
        List<List<ShootableBlaze>> suffixes,
        BlockPos startBlock,
        Vec3 playerPos,
        BowStats bowStats,
        BlockPos spot
    ) {
        Vec3 shootEye = resolveShootEyePos(startBlock, playerPos, spot);
        if (this.isBelowHigherBlazeFloor(shootEye.subtract(0.0, 1.62, 0.0))) {
            return 0;
        }
        int consecutiveHits = 0;
        for (List<ShootableBlaze> suffix : suffixes) {
            Rotation aim = BlazeSolverSupport.resolveAimRotation(this.room, shootEye, suffix.get(0), suffix, bowStats);
            if (aim == null) {
                break;
            }
            consecutiveHits++;
        }
        return consecutiveHits;
    }

    private static Vec3 resolveWarpEyePos(BlockPos startBlock, Vec3 playerPos, BlockPos spot) {
        Vec3 feetPos = Objects.equals(spot, startBlock) ? playerPos : WorldUtils.offsetFromCorner(spot, 0.5, 1.0, 0.5);
        return feetPos.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer(), feetPos), 0.0);
    }

    private static Vec3 resolveShootEyePos(BlockPos startBlock, Vec3 playerPos, BlockPos spot) {
        return Objects.equals(spot, startBlock) ? playerPos.add(0.0, 1.62, 0.0) : WorldUtils.offsetFromCorner(spot, 0.5, 2.62, 0.5);
    }

    private SolverAction.ShootAction buildShootAction(
        Vec3 eyePos,
        ShootableBlaze target,
        List<ShootableBlaze> remaining,
        BowStats bowStats
    ) {
        Rotation aim = BlazeSolverSupport.resolveAimRotation(this.room, eyePos, target, remaining, bowStats);
        if (aim == null) {
            return null;
        }
        double distance = eyePos.distanceTo(target.getEntity().position());
        return new SolverAction.ShootAction(
            target.getEntity(),
            aim,
            distance,
            (vec, rot) -> this.canHitBlazeFrom((Vec3) vec, (Rotation) rot, target)
        );
    }

    private boolean canHitBlazeFrom(Vec3 eyePos, Rotation rotation, ShootableBlaze target) {
        BowStats bowStats = this.getHeldBowType();
        if (bowStats == null) {
            return false;
        }
        return ShortbowBallisticsSolver.INSTANCE.canPosition(
            eyePos,
            rotation,
            bowStats,
            BlazeSolverSupport.buildBallisticsQuery(this.room, target, BlazeSolverFeature.getItems())
        );
    }

    private SolverAction.EtherwarpAction buildEtherwarpAction(BlockPos spot, Vec3 playerPos) {
        Vec3 eyePos = playerPos.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer(), playerPos), 0.0);
        Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, spot, eyePos, false, 0.0, 0.0F, 28, null);
        return rotation != null ? new SolverAction.EtherwarpAction(spot, rotation) : null;
    }

    private boolean isBelowHigherBlazeFloor(Vec3 feetPos) {
        return this.isHigherBlaze && feetPos.y <= 75.0;
    }

    public record BlazeTargetShot(Blaze blaze, List<BlockPos> items) {
    }
}
