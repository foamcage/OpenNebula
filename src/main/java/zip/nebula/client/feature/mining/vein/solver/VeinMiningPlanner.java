package zip.nebula.client.feature.mining.vein.solver;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.feature.mining.vein.route.MiningRoutePlan;
import zip.nebula.client.feature.mining.vein.solver.plan.VeinGridPathfinder;
import zip.nebula.client.feature.mining.vein.solver.plan.VeinNavigationGridBuilder;
import zip.nebula.client.feature.mining.vein.solver.plan.VeinSequencePlanner;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class VeinMiningPlanner {

    public static final VeinMiningPlanner INSTANCE = new VeinMiningPlanner();

    public static final List CARDINAL_OFFSETS;

    public static final List DIAGONAL_OFFSETS;

    public static final List AIM_SAMPLE_OFFSETS;

    public final long packGridCell(Vec3 vec) {
        return packGridCoords(MathKt.roundToInt(vec.x / 0.5), MathKt.roundToInt(vec.z / 0.5));
    }

    public static long packGridCoords(int gridX, int gridZ) {
        return ((long) gridX << 32) | ((long) gridZ & 0xFFFFFFFFL);
    }

    public static int unpackGridX(long cellKey) {
        return (int) (cellKey >> 32);
    }

    public static int unpackGridZ(long cellKey) {
        return (int) cellKey;
    }

    public final MiningNavigationGrid buildStandGrid(Vec3 originPos, Function2 oreFilter, Function2 standFilter) {
        return VeinNavigationGridBuilder.buildStandGrid(originPos, oreFilter, standFilter);
    }

    public final boolean isFullBlock(BlockPos pos) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return false;
        }
        return Block.isShapeFullBlock(WorldUtils.getBlockStateOrCached(pos).getCollisionShape(level, pos));
    }

    public final double wallProximityPenalty(double clearance) {
        return 20.0 * RangesKt.coerceAtLeast(1.8 - clearance, 0.0);
    }

    public final double computeWallPenaltyAt(Vec3 feetPos) {
        return this.wallProximityPenalty(VeinNavigationGridBuilder.measureWallClearance(feetPos, this::isFullBlock));
    }

    public final ShortestPathTree computeShortestPaths(MiningNavigationGrid grid, long sourceCell) {
        return VeinGridPathfinder.computeShortestPaths(grid, sourceCell);
    }

    public final List reconstructSmoothedPath(MiningNavigationGrid grid, ShortestPathTree tree, long targetCell) {
        return VeinGridPathfinder.reconstructSmoothedPath(grid, tree, targetCell);
    }

    public final List tryStraightenSegment(MiningNavigationGrid grid, List segmentCells) {
        return VeinGridPathfinder.tryStraightenSegment(grid, segmentCells);
    }

    public final Vec3 verifyAimPoint(
        BlockPos pos,
        Vec3 eyePos,
        Rotation rotation,
        double reach,
        List obstacles,
        Set ignoredBlocks
    ) {
        return VeinSequencePlanner.verifyAimPoint(pos, eyePos, rotation, reach, obstacles, ignoredBlocks);
    }

    public final Vec3 findValidAimPoint(BlockPos pos, Vec3 eyePos, double reach, List obstacles, Set ignoredBlocks) {
        return VeinSequencePlanner.findValidAimPoint(pos, eyePos, reach, obstacles, ignoredBlocks);
    }

    public static Vec3 findValidAimPointDefault(
        VeinMiningPlanner planner,
        BlockPos pos,
        Vec3 eyePos,
        double reach,
        List obstacles,
        Set ignoredBlocks,
        int mask,
        Object marker
    ) {
        Set effectiveIgnored = (mask & 16) != 0 ? SetsKt.emptySet() : ignoredBlocks;
        return planner.findValidAimPoint(pos, eyePos, reach, obstacles, effectiveIgnored);
    }

    public final double projectAlongDirection(BlockPos pos, Vec3 origin, Vec3 direction) {
        return ((double) pos.getX() + 0.5 - origin.x) * direction.x + ((double) pos.getZ() + 0.5 - origin.z) * direction.z;
    }

    public final Vec3 resolveSweepDirection(Collection blocks, Vec3 originFeet, Vec3 preferredDir) {
        return VeinSequencePlanner.resolveSweepDirection(blocks, originFeet, preferredDir);
    }

    public final MiningRoutePlan planVeinSequence(
        MiningNavigationGrid grid,
        List candidateBlocks,
        double eyeHeight,
        double reach,
        double spreadFactor,
        Vec3 initialLookDir,
        Vec3 preferredSweepDir,
        double crouchEyeOffset,
        boolean currentlyCrouched,
        int currentStandStreak,
        double speedMultiplier,
        Set ignoredBlocks,
        List obstacles,
        Function1 blockCostFn
    ) {
        return VeinSequencePlanner.planVeinSequence(
            grid,
            candidateBlocks,
            eyeHeight,
            reach,
            spreadFactor,
            initialLookDir,
            preferredSweepDir,
            crouchEyeOffset,
            currentlyCrouched,
            currentStandStreak,
            speedMultiplier,
            ignoredBlocks,
            obstacles,
            blockCostFn
        );
    }

    public final List findPathFromPosition(MiningNavigationGrid grid, Vec3 currentPos, long targetCell) {
        return VeinGridPathfinder.findPathFromPosition(grid, currentPos, targetCell);
    }

    public final boolean isBlockExposed(BlockPos pos, Set ignoredBlocks) {
        for (Object rawDir : DirectionEntriesHolder.DIRECTION_ENTRIES) {
            Direction direction = (Direction) rawDir;
            BlockPos neighbor = pos.relative(direction);
            if (ignoredBlocks.contains(neighbor) || !INSTANCE.isFullBlock(neighbor)) {
                return true;
            }
        }
        return false;
    }

    public static final Double cachedStandSurfaceY(HashMap map, Function2 oreFilter, Function2 standFilter, BlockPos pos) {
        @SuppressWarnings("unchecked")
        Map<BlockPos, Double> typed = map;
        return VeinNavigationGridBuilder.cachedStandSurfaceY(typed, oreFilter, standFilter, pos);
    }

    public static final Pair findStandableColumnY(Function1 callback, HashSet set, int x, int z, double refY) {
        @SuppressWarnings("unchecked")
        Function1<BlockPos, Double> typedLookup = callback;
        @SuppressWarnings("unchecked")
        Set<BlockPos> typedSet = set;
        return VeinNavigationGridBuilder.findStandableColumnY(typedLookup, typedSet, x, z, refY);
    }

    public static final Pair resolveStandCell(Function3 content, int gridX, int gridZ, double refY) {
        return VeinNavigationGridBuilder.resolveStandCellWithColumnLookup(
            (bx, bz, y) -> (Pair) content.invoke(bx, bz, y),
            gridX,
            gridZ,
            refY
        );
    }

    public static final boolean cachedIsFullBlock(HashMap map, BlockPos pos) {
        @SuppressWarnings("unchecked")
        Map<BlockPos, Boolean> typed = map;
        return VeinNavigationGridBuilder.cachedIsFullBlock(typed, pos);
    }

    public static final double measureWallClearanceWithCache(Function1 callback, Vec3 feetPos) {
        @SuppressWarnings("unchecked")
        Function1<BlockPos, Boolean> typed = callback;
        return VeinNavigationGridBuilder.measureWallClearance(feetPos, typed);
    }

    public static final Long resolveNeighborCell(MiningNavigationGrid grid, long cellKey, int dx, int dz) {
        return VeinGridPathfinder.resolveNeighborCell(grid, cellKey, dx, dz);
    }

    public static final Long previousPathCell(ShortestPathTree tree, long cellKey) {
        return VeinGridPathfinder.previousPathCell(tree, cellKey);
    }

    public static final boolean isBlockNotIgnored(Set ignoredBlocks, BlockPos pos, BlockState state) {
        return !ignoredBlocks.contains(pos);
    }

    static {
        Pair[] cardinals = new Pair[] { TuplesKt.to(1, 0), TuplesKt.to(-1, 0), TuplesKt.to(0, 1), TuplesKt.to(0, -1) };
        CARDINAL_OFFSETS = CollectionsKt.listOf(cardinals);
        Pair[] diagonals = new Pair[] { TuplesKt.to(1, 1), TuplesKt.to(1, -1), TuplesKt.to(-1, 1), TuplesKt.to(-1, -1) };
        DIAGONAL_OFFSETS = CollectionsKt.listOf(diagonals);
        Pair[] aimSamples = new Pair[] { TuplesKt.to(0.2, 0.0), TuplesKt.to(-0.2, 0.0), TuplesKt.to(0.0, 0.2), TuplesKt.to(0.0, -0.2) };
        AIM_SAMPLE_OFFSETS = CollectionsKt.listOf(aimSamples);
    }

    public record BlockTargetCandidate(
        BlockPos blockPos,
        StandSpot standSpot,
        Vec3 aimDirection,
        double cost,
        double travelDistance,
        Vec3 aimPoint,
        boolean crouched
    ) {
        public BlockTargetCandidate(
            BlockPos blockPos,
            StandSpot standSpot,
            Vec3 aimDirection,
            double cost,
            double travelDistance
        ) {
            this(blockPos, standSpot, aimDirection, cost, travelDistance, null, false);
        }

        public BlockTargetCandidate withAim(Vec3 newAimPoint, boolean newCrouched) {
            return new BlockTargetCandidate(
                this.blockPos,
                this.standSpot,
                this.aimDirection,
                this.cost,
                this.travelDistance,
                newAimPoint,
                newCrouched
            );
        }

        public BlockPos getBlockPos() {
            return this.blockPos;
        }

        public StandSpot getStandSpot() {
            return this.standSpot;
        }

        public Vec3 getAimDirection() {
            return this.aimDirection;
        }

        public double getCost() {
            return this.cost;
        }

        public double getTravelDistance() {
            return this.travelDistance;
        }

        public Vec3 getAimPoint() {
            return this.aimPoint;
        }

        public boolean isCrouched() {
            return this.crouched;
        }
    }

    public static final class DirectionEntriesHolder {

        public static final EnumEntries DIRECTION_ENTRIES = EnumEntriesKt.enumEntries(Direction.values());
    }

    public record ShortestPathTree(long sourceCell, Map distances, Map predecessors) {

        public long getSourceCell() {
            return this.sourceCell;
        }

        public Map getDistances() {
            return this.distances;
        }

        public Map getPredecessors() {
            return this.predecessors;
        }
    }

    public record StandSpot(long cellKey, Vec3 feetPos, Vec3 eyePos, List reachableBlocks, double wallPenalty) {

        public long getCellKey() {
            return this.cellKey;
        }

        public Vec3 getFeetPos() {
            return this.feetPos;
        }

        public Vec3 getEyePos() {
            return this.eyePos;
        }

        public List getReachableBlocks() {
            return this.reachableBlocks;
        }

        public double getWallPenalty() {
            return this.wallPenalty;
        }
    }
}
