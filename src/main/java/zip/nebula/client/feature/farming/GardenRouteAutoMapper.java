package zip.nebula.client.feature.farming;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.farming.macro.FarmGridSpot;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingNode;
import zip.nebula.client.feature.farming.route.FarmingPosition;
import zip.nebula.client.feature.farming.route.FarmingRotation;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.CachedBlockAccessor;

public final class GardenRouteAutoMapper {
    public static final GardenRouteAutoMapper INSTANCE = new GardenRouteAutoMapper();

    @SuppressWarnings({"rawtypes", "unchecked"})
    public final ItemsHolder computeNativeFarmSetup(FarmSetup farmSetup) {
        List nodes = farmSetup.getNodes();
        FarmingNode lastNode = (FarmingNode) CollectionsKt.lastOrNull(nodes);
        if (lastNode == null) {
            return new ItemsHolder(CollectionsKt.emptyList(), null, null);
        }

        GardenPlotScanner scanner = new GardenPlotScanner();
        FarmGridSpot currentSpot = scanner.computeFarmGridSpot(lastNode.getPos());
        if (currentSpot == null) {
            return new ItemsHolder(CollectionsKt.emptyList(), null, lastNode.getPos().getBlockPos());
        }

        FarmingRotation baseRotation = farmSetup.isSameRotation()
            ? ((FarmingNode) CollectionsKt.first(nodes)).getRotation()
            : lastNode.getRotation();
        FarmingRotationHolder rotHolder = new FarmingRotationHolder(baseRotation, lastNode.getInput());
        GardenPlotScannerHolder scannerHolder = new GardenPlotScannerHolder(
            scanner,
            rotHolder.isEnabled(),
            this.resolveItemSetForFarmSetup(farmSetup)
        );

        List<Direction> matchingDirs = this.findMatchingDirections(rotHolder, lastNode.getInput());
        if (matchingDirs.isEmpty()) {
            return new ItemsHolder(CollectionsKt.emptyList(), null, currentSpot.getBlockPos());
        }

        Direction laneDir = this.chooseBestInitialDirection(matchingDirs, scannerHolder, currentSpot);
        Direction turnDir = (Direction) CollectionsKt.singleOrNull(CollectionsKt.minus(matchingDirs, laneDir));
        return this.traceGeneratedRoute(scannerHolder, rotHolder, currentSpot, laneDir, turnDir);
    }

    private List<Direction> findMatchingDirections(FarmingRotationHolder rotHolder, FarmingInput input) {
        List<Direction> matchingDirs = new ArrayList<>();
        Vec3 inputVec = rotHolder.resolveVecForFarmingInput(input);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (inputVec.dot(this.resolveVecForDirection(dir)) > 0.3) {
                matchingDirs.add(dir);
            }
        }
        return matchingDirs;
    }

    private Direction chooseBestInitialDirection(
        List<Direction> matchingDirs,
        GardenPlotScannerHolder scannerHolder,
        FarmGridSpot currentSpot
    ) {
        Iterator<Direction> dirIt = matchingDirs.iterator();
        Direction bestDir = dirIt.next();
        if (!dirIt.hasNext()) {
            return bestDir;
        }

        int bestDist = this.resolveCountForFarmGridSpot(
            scannerHolder.transformFarmGridSpot(currentSpot, bestDir, false),
            currentSpot
        );
        while (dirIt.hasNext()) {
            Direction candidate = dirIt.next();
            int candDist = this.resolveCountForFarmGridSpot(
                scannerHolder.transformFarmGridSpot(currentSpot, candidate, false),
                currentSpot
            );
            if (bestDist < candDist) {
                bestDir = candidate;
                bestDist = candDist;
            }
        }
        return bestDir;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private ItemsHolder traceGeneratedRoute(
        GardenPlotScannerHolder scannerHolder,
        FarmingRotationHolder rotHolder,
        FarmGridSpot startSpot,
        Direction initialLaneDir,
        Direction initialTurnDir
    ) {
        FarmGridSpot currentSpot = startSpot;
        Direction laneDir = initialLaneDir;
        Direction turnDir = initialTurnDir;
        List generatedNodes = new ArrayList();

        while (generatedNodes.size() < 300) {
            FarmGridSpot laneEnd = GardenPlotScannerHolder.computeFarmGridSpot(
                scannerHolder,
                currentSpot,
                laneDir,
                false,
                4,
                null
            );
            if (Objects.equals(laneEnd, currentSpot)) {
                return new ItemsHolder(generatedNodes, null, currentSpot.getBlockPos());
            }

            Direction oppositeDir = laneDir.getOpposite();
            if (laneEnd.getYValue() - currentSpot.getYValue() < -0.6 && scannerHolder.canHandleFarmGridSpot(laneEnd, oppositeDir, 1)) {
                generatedNodes.add(rotHolder.computeFarmingNode(laneEnd, oppositeDir, turnDir));
                currentSpot = laneEnd;
                laneDir = oppositeDir;
                continue;
            }

            List<Pair<Direction, FarmGridSpot>> validTurns = collectValidTurns(scannerHolder, laneEnd, laneDir, turnDir, oppositeDir);
            if (validTurns.isEmpty()) {
                return new ItemsHolder(generatedNodes, FarmRouteUtils.toRoutePos(laneEnd.getBlockPos()), null);
            }

            Pair<Direction, FarmGridSpot> chosen = CollectionsKt.singleOrNull(validTurns);
            if (chosen == null) {
                return new ItemsHolder(generatedNodes, null, laneEnd.getBlockPos());
            }

            Direction chosenTurn = chosen.component1();
            FarmGridSpot nextSpot = chosen.component2();
            generatedNodes.add(rotHolder.computeFarmingNode(laneEnd, chosenTurn, laneDir));
            generatedNodes.add(rotHolder.computeFarmingNode(nextSpot, oppositeDir, chosenTurn));
            currentSpot = nextSpot;
            laneDir = oppositeDir;
            turnDir = chosenTurn;
        }

        return new ItemsHolder(generatedNodes, null, currentSpot.getBlockPos());
    }

    private static List<Pair<Direction, FarmGridSpot>> collectValidTurns(
        GardenPlotScannerHolder scannerHolder,
        FarmGridSpot laneEnd,
        Direction laneDir,
        Direction turnDir,
        Direction oppositeDir
    ) {
        List<Direction> candidateTurns = turnDir != null
            ? CollectionsKt.listOf(turnDir)
            : CollectionsKt.listOf(new Direction[]{laneDir.getClockWise(), laneDir.getCounterClockWise()});
        List<Pair<Direction, FarmGridSpot>> validTurns = new ArrayList<>();
        for (Direction candTurn : candidateTurns) {
            FarmGridSpot nextLaneStart = scannerHolder.transformFarmGridSpotAlt(laneEnd, candTurn, oppositeDir);
            if (nextLaneStart != null) {
                validTurns.add(TuplesKt.to(candTurn, nextLaneStart));
            }
        }
        return validTurns;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private Set resolveItemSetForFarmSetup(FarmSetup farmSetup) {
        Set visited = new LinkedHashSet();
        for (Object item : CollectionsKt.zipWithNext(farmSetup.getNodes())) {
            Pair pair = (Pair) item;
            FarmingNode start = (FarmingNode) pair.component1();
            FarmingNode end = (FarmingNode) pair.component2();
            BlockPos startPos = start.getPos().getBlockPos();
            BlockPos endPos = end.getPos().getBlockPos().atY(start.getPos().getY());
            for (BlockPos pos : BlockPos.betweenClosed(startPos, endPos)) {
                visited.add(pos.immutable());
            }
        }
        return visited;
    }

    private int resolveCountForFarmGridSpot(FarmGridSpot farmGridSpot, FarmGridSpot farmGridSpot2) {
        return Math.abs(farmGridSpot.getXValue() - farmGridSpot2.getXValue())
            + Math.abs(farmGridSpot.getZValue() - farmGridSpot2.getZValue());
    }

    private Vec3 resolveVecForDirection(Direction direction) {
        return Vec3.atLowerCornerOf(direction.getUnitVec3i());
    }

    public static final Vec3 computeVec(GardenRouteAutoMapper gardenRouteAutoMapper, Direction direction) {
        return gardenRouteAutoMapper.resolveVecForDirection(direction);
    }

    public enum DirectionAlt {
        FORWARD(1.0, 0.0),
        BACKWARD(-1.0, 0.0),
        LEFT(0.0, -1.0),
        RIGHT(0.0, 1.0);

        public final double distance;
        public final double distancePrimary;
        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        DirectionAlt(double distance2, double distancePrimary2) {
            this.distance = distance2;
            this.distancePrimary = distancePrimary2;
        }

        public final Vec3 resolveVecForDistance(double doubleVal) {
            return new Vec3(
                -Math.sin(doubleVal) * this.distance - Math.cos(doubleVal) * this.distancePrimary,
                0.0,
                Math.cos(doubleVal) * this.distance - Math.sin(doubleVal) * this.distancePrimary
            );
        }

        public final boolean canHandleFarmingInput(FarmingInput farmingInput) {
            return switch (this) {
                case FORWARD -> farmingInput.isForward();
                case BACKWARD -> farmingInput.isBackward();
                case LEFT -> farmingInput.isLeft();
                case RIGHT -> farmingInput.isRight();
                default -> throw new NoWhenBranchMatchedException();
            };
        }

        public final FarmingInput transformFarmingInput(FarmingInput farmingInput) {
            return FarmingInput.copyWithDefaults(
                farmingInput,
                this == FORWARD,
                this == BACKWARD,
                this == LEFT,
                this == RIGHT,
                false,
                false,
                false,
                112,
                null
            );
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }
    }

    public static final class ItemsHolder {
        @SuppressWarnings("rawtypes")
        public final List items;
        public final FarmingPosition farmingPosition;
        public final BlockPos blockPos;

        @SuppressWarnings("rawtypes")
        public ItemsHolder(List items2, FarmingPosition farmingPosition2, BlockPos blockPos2) {
            this.items = items2;
            this.farmingPosition = farmingPosition2;
            this.blockPos = blockPos2;
        }

        @SuppressWarnings("rawtypes")
        public final List getItems() {
            return this.items;
        }

        public final FarmingPosition getFarmingPosition() {
            return this.farmingPosition;
        }

        public final BlockPos getBlockPos() {
            return this.blockPos;
        }
    }

    public static final class GardenPlotScannerHolder {
        public final GardenPlotScanner gardenPlotScanner;
        public final boolean enabled;
        @SuppressWarnings("rawtypes")
        public final Set itemSet;

        @SuppressWarnings("rawtypes")
        public GardenPlotScannerHolder(GardenPlotScanner gardenPlotScanner2, boolean enabled2, Set itemSet2) {
            this.gardenPlotScanner = gardenPlotScanner2;
            this.enabled = enabled2;
            this.itemSet = itemSet2;
        }

        @SuppressWarnings("unchecked")
        public final FarmGridSpot transformFarmGridSpot(FarmGridSpot farmGridSpot, Direction direction, boolean markVisited) {
            FarmGridSpot current = farmGridSpot;
            for (int idx = 0; idx < 512; idx++) {
                FarmGridSpot next = this.gardenPlotScanner.transformFarmGridSpot(current, direction);
                if (next == null) {
                    break;
                }
                if (markVisited) {
                    this.itemSet.add(next.getBlockPos());
                }
                current = next;
            }
            return current;
        }

        public static FarmGridSpot computeFarmGridSpot(
            GardenPlotScannerHolder gardenPlotScannerHolder,
            FarmGridSpot farmGridSpot,
            Direction direction,
            boolean flag,
            int idx,
            Object obj
        ) {
            boolean markVisited = (idx & 4) != 0 || flag;
            return gardenPlotScannerHolder.transformFarmGridSpot(farmGridSpot, direction, markVisited);
        }

        public final FarmGridSpot transformFarmGridSpotAlt(FarmGridSpot farmGridSpot, Direction direction, Direction direction2) {
            FarmGridSpot current = farmGridSpot;
            int idx = 0;
            for (; idx < 512; idx++) {
                FarmGridSpot next = this.gardenPlotScanner.transformFarmGridSpot(current, direction);
                if (next == null || !next.canHandleFarmGridSpot(current)) {
                    break;
                }
                current = next;
                if (!this.enabled && this.canHandleFarmGridSpot(current, direction2, 4)) {
                    return current;
                }
            }
            if (idx >= 512) {
                return null;
            }
            boolean validEnd = this.enabled
                && !Objects.equals(current, farmGridSpot)
                && this.canHandleFarmGridSpot(current, direction2, 1);
            return validEnd ? current : null;
        }

        public final boolean canHandleFarmGridSpot(FarmGridSpot farmGridSpot, Direction direction, int steps) {
            FarmGridSpot current = farmGridSpot;
            for (int index = 0; index < steps; index++) {
                FarmGridSpot next = this.gardenPlotScanner.transformFarmGridSpot(current, direction);
                if (next == null || !next.canHandleFarmGridSpot(current) || this.itemSet.contains(next.getBlockPos())) {
                    return false;
                }
                current = next;
            }
            return true;
        }
    }

    public static final class FarmingRotationHolder {
        public final FarmingRotation farmingRotation;
        public final FarmingInput farmingInput;
        public final double distance;
        public final boolean enabled;

        public FarmingRotationHolder(FarmingRotation farmingRotation2, FarmingInput farmingInput2) {
            this.farmingRotation = farmingRotation2;
            this.farmingInput = farmingInput2;
            this.distance = Math.toRadians(this.farmingRotation.getYaw());
            float snappedYaw = Rotation.COMPANION.resolveFactorSecondary(this.farmingRotation.getYaw());
            float yawDelta = Rotation.COMPANION.resolveFactorAlt(this.farmingRotation.getYaw() - snappedYaw);
            this.enabled = Math.abs(yawDelta) > 20.0F;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final Vec3 resolveVecForFarmingInput(FarmingInput farmingInput2) {
            Vec3 vec = Vec3.ZERO;
            for (Object item : DirectionAlt.getEntries()) {
                DirectionAlt directionAlt = (DirectionAlt) item;
                if (directionAlt.canHandleFarmingInput(farmingInput2)) {
                    vec = vec.add(directionAlt.resolveVecForDistance(this.distance));
                }
            }
            return vec;
        }

        public final FarmingNode computeFarmingNode(FarmGridSpot farmGridSpot, Direction direction, Direction direction2) {
            Iterator<?> it = DirectionAlt.getEntries().iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            }

            DirectionAlt bestDir = (DirectionAlt) it.next();
            double bestScore = this.scoreDirection(bestDir, direction, direction2);
            while (it.hasNext()) {
                DirectionAlt candidate = (DirectionAlt) it.next();
                double candidateScore = this.scoreDirection(candidate, direction, direction2);
                if (Double.compare(bestScore, candidateScore) < 0) {
                    bestDir = candidate;
                    bestScore = candidateScore;
                }
            }

            return new FarmingNode(
                FarmRouteUtils.toRoutePos(farmGridSpot.getBlockPos()),
                this.farmingRotation,
                bestDir.transformFarmingInput(this.farmingInput)
            );
        }

        private double scoreDirection(DirectionAlt candidate, Direction primaryDir, Direction secondaryDir) {
            Vec3 moveVec = candidate.resolveVecForDistance(this.distance);
            double primaryScore = moveVec.dot(GardenRouteAutoMapper.computeVec(GardenRouteAutoMapper.INSTANCE, primaryDir));
            if (!this.enabled || secondaryDir == null) {
                return primaryScore;
            }
            double secondaryScore = moveVec.dot(GardenRouteAutoMapper.computeVec(GardenRouteAutoMapper.INSTANCE, secondaryDir)) / 2.0;
            return primaryScore + secondaryScore;
        }
    }

    public static final class GardenPlotScanner {
        public final CachedBlockAccessor context = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        @JvmField
        public static final int COUNT = CachedBlockAccessor.COMPOSE_STABILITY;
        @SuppressWarnings("rawtypes")
        public static final Set itemSet;

        static {
            Block[] blocks = new Block[]{Blocks.MELON, Blocks.PUMPKIN, Blocks.CARVED_PUMPKIN, Blocks.CACTUS};
            itemSet = SetsKt.setOf(blocks);
        }

        public final FarmGridSpot computeFarmGridSpot(FarmingPosition farmingPosition) {
            Double surfaceY = this.resolveScoreForCount(
                farmingPosition.getX(),
                farmingPosition.getY(),
                farmingPosition.getZ(),
                farmingPosition.getY() + 1.0
            );
            return surfaceY != null
                ? new FarmGridSpot(farmingPosition.getX(), farmingPosition.getZ(), surfaceY)
                : null;
        }

        public final FarmGridSpot transformFarmGridSpot(FarmGridSpot farmGridSpot, Direction direction) {
            int nextX = farmGridSpot.getXValue() + direction.getStepX();
            int nextZ = farmGridSpot.getZValue() + direction.getStepZ();
            int topY = (int) Math.floor(farmGridSpot.getYValue() + 0.6);
            int bottomY = (int) Math.floor(farmGridSpot.getYValue()) - 12;

            Double surfaceY = null;
            for (int y = topY; y >= bottomY; y--) {
                Double candidateY = this.resolveScoreForCount(nextX, y, nextZ, farmGridSpot.getYValue() + 0.6);
                if (candidateY != null) {
                    surfaceY = candidateY;
                    break;
                }
            }

            if (surfaceY == null || !this.canHandleCount(nextX, nextZ, Math.max(surfaceY, farmGridSpot.getYValue()))) {
                return null;
            }

            FarmGridSpot nextSpot = new FarmGridSpot(nextX, nextZ, surfaceY);
            Block blockAtSpot = this.context.getBlockState(nextX, nextSpot.getBlockPos().getY(), nextZ).getBlock();
            return !itemSet.contains(blockAtSpot) ? nextSpot : null;
        }

        private Double resolveScoreForCount(int x, int y, int z, double maxAllowedY) {
            Double highestY = null;
            for (AABB bounds : this.resolveItemsForCount(x, y, z)) {
                if (bounds.maxY <= maxAllowedY + 1.0E-4 && (highestY == null || bounds.maxY > highestY)) {
                    highestY = bounds.maxY;
                }
            }
            return highestY;
        }

        private boolean canHandleCount(int x, int z, double baseY) {
            int minY = (int) Math.floor(baseY);
            int maxY = (int) Math.floor(baseY + 1.8);
            for (int y = minY; y <= maxY; y++) {
                if (this.hasBlockingCollision(x, y, z, baseY)) {
                    return false;
                }
            }
            return true;
        }

        private boolean hasBlockingCollision(int x, int y, int z, double baseY) {
            for (AABB bounds : this.resolveItemsForCount(x, y, z)) {
                if (bounds.minY < baseY + 1.8 - 1.0E-4 && bounds.maxY > baseY + 1.0E-4) {
                    return true;
                }
            }
            return false;
        }

        private List<AABB> resolveItemsForCount(int x, int y, int z) {
            BlockPos pos = new BlockPos(x, y, z);
            List<AABB> rawBoxes = this.context
                .getBlockState(x, y, z)
                .getCollisionShape(MinecraftAccessor.getLevel(), pos)
                .toAabbs();
            List<AABB> filtered = new ArrayList<>();
            for (AABB bounds : rawBoxes) {
                AABB worldBox = bounds.move(pos);
                if (worldBox.maxX > x + 0.2
                    && worldBox.minX < (x + 1) - 0.2
                    && worldBox.maxZ > z + 0.2
                    && worldBox.minZ < (z + 1) - 0.2) {
                    filtered.add(worldBox);
                }
            }
            return filtered;
        }
    }
}
