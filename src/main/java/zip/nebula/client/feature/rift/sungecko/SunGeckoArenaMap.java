package zip.nebula.client.feature.rift.sungecko;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SunGeckoArenaMap {

    public static final SunGeckoArenaMap.Companion COMPANION = new SunGeckoArenaMap.Companion(null);

    public static final List ITEMS;

    public static final AABB REGION_BOUNDS = new AABB(0.2, 0.0, 0.2, 0.8, 1.0, 0.8);

    public static final Map ENTRIES_BY_KEY;

    public final AABB cell;

    public final Map cost;

    public final Map entriesByKey;

    public final Set trackedSet;

    public final Map activeEntriesByKey;

    static {
        Pair[] neighborOffsets = new Pair[] {
            TuplesKt.to(1, 0),
            TuplesKt.to(-1, 0),
            TuplesKt.to(0, 1),
            TuplesKt.to(0, -1),
            TuplesKt.to(1, 1),
            TuplesKt.to(1, -1),
            TuplesKt.to(-1, 1),
            TuplesKt.to(-1, -1)
        };
        ITEMS = CollectionsKt.listOf(neighborOffsets);
        Pair[] wallBoxes = new Pair[] {
            TuplesKt.to(Direction.NORTH, new AABB(0.2, 0.0, 0.0, 0.8, 1.0, 0.2)),
            TuplesKt.to(Direction.SOUTH, new AABB(0.2, 0.0, 0.8, 0.8, 1.0, 1.0)),
            TuplesKt.to(Direction.WEST, new AABB(0.0, 0.0, 0.2, 0.2, 1.0, 0.8)),
            TuplesKt.to(Direction.EAST, new AABB(0.8, 0.0, 0.2, 1.0, 1.0, 0.8))
        };
        ENTRIES_BY_KEY = MapsKt.mapOf(wallBoxes);
    }

    public SunGeckoArenaMap(AABB cell, Map cost, Map entriesByKey) {
        this.cell = cell;
        this.cost = cost;
        this.entriesByKey = entriesByKey;
        this.trackedSet = this.cost.keySet();
        this.activeEntriesByKey = this.buildReverseEdgesMap();
    }

    public static final BlockPos resolveBlockPos(BlockPos pos, int dx, int dz, int dy) {
        return pos.offset(dx, dy, dz);
    }

    public static final BlockPos resolveBlockPos(BlockPos pos, int dy) {
        return pos.offset(0, dy, 0);
    }

    public static final BlockPos resolveBlockPosNow(BlockPos pos, int dy) {
        return pos.offset(0, dy, 0);
    }

    public static final Map getENTRIES_BY_KEY() {
        return ENTRIES_BY_KEY;
    }

    public static final AABB getREGION_BOUNDS() {
        return REGION_BOUNDS;
    }

    public final Set getTrackedSet() {
        return this.trackedSet;
    }

    public final Map getActiveEntriesByKey() {
        return this.activeEntriesByKey;
    }

    public final AABB getCell() {
        return this.cell;
    }

    public final Vec3 resolvePosition(BlockPos pos) {
        return new Vec3((double) pos.getX() + 0.5, this.resolveBlockPos(pos), (double) pos.getZ() + 0.5);
    }

    public final double resolveBlockPos(BlockPos pos) {
        return ((Number) MapsKt.getValue(this.cost, pos)).doubleValue();
    }

    public final boolean canBlockPos(BlockPos pos) {
        return this.cost.containsKey(pos);
    }

    public final boolean canBlockPosNow(BlockPos pos, BlockPos target) {
        int dx = Integer.signum(target.getX() - pos.getX());
        int dz = Integer.signum(target.getZ() - pos.getZ());
        if (dx == 0 || dz == 0) {
            return this.canStepDirectly(pos, target);
        }
        BlockPos stepX = pos.offset(dx, 0, 0);
        BlockPos stepZ = pos.offset(0, 0, dz);
        return this.canStepDirectly(pos, stepX)
            && this.canStepDirectly(stepX, target)
            && this.canStepDirectly(pos, stepZ)
            && this.canStepDirectly(stepZ, target);
    }

    public final BlockPos resolveBlockPosAlt(Vec3 vec) {
        return this.findStandingCellBelow(vec, 8);
    }

    public final BlockPos resolveBlockPosNow(Vec3 vec) {
        return this.findStandingCellBelow(vec, 3);
    }

    public final BlockPos resolveBlockPosAlt(Vec3 vec, double referenceY) {
        BlockPos basePos = BlockPos.containing(vec.x, referenceY + 0.01, vec.z);
        for (int dy = 1; dy >= -1; dy--) {
            BlockPos candidate = resolveBlockPos(basePos, dy);
            if (this.canBlockPos(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    public final List collectItems(BlockPos pos) {
        double currentHeight = this.resolveBlockPos(pos);
        List edges = new ArrayList();
        for (Object item : ITEMS) {
            Pair pair = (Pair) item;
            int dx = ((Number) pair.component1()).intValue();
            int dz = ((Number) pair.component2()).intValue();
            SunGeckoArenaMap.Edge edge = this.tryBuildNeighborEdge(pos, currentHeight, dx, dz);
            if (edge != null) {
                edges.add(edge);
            }
        }
        return edges;
    }

    private SunGeckoArenaMap.Edge tryBuildNeighborEdge(BlockPos pos, double currentHeight, int dx, int dz) {
        boolean diagonal = dx != 0 && dz != 0;
        if (diagonal && (!this.canBlockPos(pos.offset(dx, 0, 0)) || !this.canBlockPos(pos.offset(0, 0, dz)))) {
            return null;
        }
        BlockPos target = this.findReachableNeighborCell(pos, currentHeight, dx, dz);
        if (target == null || !this.canBlockPosNow(pos, target)) {
            return null;
        }
        double baseCost = diagonal ? Math.sqrt(2.0) : 1.0;
        double climbPenalty = this.resolveBlockPos(target) - currentHeight > 0.6 ? 1.0 : 0.0;
        return new SunGeckoArenaMap.Edge(target, baseCost + climbPenalty);
    }

    private BlockPos findReachableNeighborCell(BlockPos pos, double currentHeight, int dx, int dz) {
        for (int dy = 1; dy >= -3; dy--) {
            BlockPos candidate = resolveBlockPos(pos, dx, dz, dy);
            if (!this.canBlockPos(candidate)) {
                continue;
            }
            double deltaY = this.resolveBlockPos(candidate) - currentHeight;
            if (deltaY >= -3.0 && deltaY <= 1.0) {
                return candidate;
            }
        }
        return null;
    }

    private Map buildReverseEdgesMap() {
        HashMap reverseMap = new HashMap();
        for (Object rawPos : this.trackedSet) {
            BlockPos source = (BlockPos) rawPos;
            for (Object rawEdge : this.collectItems(source)) {
                SunGeckoArenaMap.Edge edge = (SunGeckoArenaMap.Edge) rawEdge;
                List incoming = (List) reverseMap.computeIfAbsent(edge.getCell(), key -> new ArrayList());
                incoming.add(new SunGeckoArenaMap.Edge(source, edge.getCost()));
            }
        }
        return reverseMap;
    }

    private boolean canStepDirectly(BlockPos from, BlockPos to) {
        return !this.hasBlockingWall(from, to.getX() - from.getX(), to.getZ() - from.getZ())
            && !this.hasBlockingWall(to, from.getX() - to.getX(), from.getZ() - to.getZ());
    }

    private boolean hasBlockingWall(BlockPos pos, int dx, int dz) {
        Set blockedDirs = (Set) this.entriesByKey.get(pos);
        if (blockedDirs == null || blockedDirs.isEmpty()) {
            return false;
        }
        for (Object item : blockedDirs) {
            Direction direction = (Direction) item;
            if ((dx != 0 && direction.getStepX() == dx) || (dz != 0 && direction.getStepZ() == dz)) {
                return true;
            }
        }
        return false;
    }

    private BlockPos findStandingCellBelow(Vec3 vec, int maxDrop) {
        BlockPos basePos = BlockPos.containing(vec.x, vec.y + 0.01, vec.z);
        for (int dy = 1; dy >= -maxDrop; dy--) {
            BlockPos candidate = resolveBlockPosNow(basePos, dy);
            if (this.canBlockPos(candidate) && this.resolveBlockPos(candidate) <= vec.y + 0.6) {
                return candidate;
            }
        }
        return null;
    }

    public static final class Edge {

        public final BlockPos cell;

        public final double cost;

        public Edge(BlockPos cell, double cost) {
            this.cell = cell;
            this.cost = cost;
        }

        public final BlockPos getCell() {
            return this.cell;
        }

        public final double getCost() {
            return this.cost;
        }

        public final BlockPos getCellComponent() {
            return this.cell;
        }

        public final double getCostComponent() {
            return this.cost;
        }

        @Override
        public String toString() {
            return "Edge(cell=" + this.cell + ", cost=" + this.cost + ")";
        }

        @Override
        public int hashCode() {
            return this.cell.hashCode() * 31 + Double.hashCode(this.cost);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof SunGeckoArenaMap.Edge edge)) {
                return false;
            }
            return Objects.equals(this.cell, edge.cell) && Double.compare(this.cost, edge.cost) == 0;
        }
    }

    public static final class Companion {

        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final SunGeckoArenaMap resolveSunGeckoArenaMap(ClientLevel level, Entity entity) {
            BlockPos seedPos = this.findSeedPosition(level, entity);
            if (seedPos == null) {
                return null;
            }
            LongOpenHashSet openAirSet = this.floodFillArenaAir(level, seedPos);
            if (openAirSet == null) {
                return null;
            }
            List airPositions = new ArrayList(openAirSet.size());
            for (Object item : openAirSet) {
                airPositions.add(BlockPos.of((Long) item));
            }
            Map floorHeights = this.buildFloorHeightMap(level, openAirSet, airPositions);
            AABB bounds = AABB.of((BoundingBox) BoundingBox.encapsulatingPositions(airPositions).get());
            Map wallDirections = this.buildWallDirectionsMap(level, floorHeights.keySet());
            return new SunGeckoArenaMap(bounds, floorHeights, wallDirections);
        }

        private BlockPos findSeedPosition(ClientLevel level, Entity entity) {
            BlockPos eyePos = BlockPos.containing(entity.getEyePosition());
            if (level.isLoaded(eyePos) && this.isEmptyCollision(level, eyePos)) {
                return eyePos;
            }
            BlockPos feetPos = entity.blockPosition();
            if (level.isLoaded(feetPos) && this.isEmptyCollision(level, feetPos)) {
                return feetPos;
            }
            return null;
        }

        private LongOpenHashSet floodFillArenaAir(ClientLevel level, BlockPos origin) {
            LongOpenHashSet openAir = new LongOpenHashSet();
            LongOpenHashSet partialAir = new LongOpenHashSet();
            LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
            MutableBlockPos cursor = new MutableBlockPos();
            openAir.add(origin.asLong());
            queue.enqueue(origin.asLong());
            while (!queue.isEmpty()) {
                long packed = queue.dequeueLong();
                if (!this.expandFloodStep(level, origin, packed, cursor, openAir, partialAir, queue)) {
                    return null;
                }
            }
            openAir.addAll(partialAir);
            return openAir;
        }

        private boolean expandFloodStep(
            ClientLevel level,
            BlockPos origin,
            long packed,
            MutableBlockPos cursor,
            LongOpenHashSet openAir,
            LongOpenHashSet partialAir,
            LongArrayFIFOQueue queue
        ) {
            int x = BlockPos.getX(packed);
            int y = BlockPos.getY(packed);
            int z = BlockPos.getZ(packed);
            for (Object rawDir : SunGeckoArenaMap.Companion.DirectionEntriesCache.ENUM_ENTRIES) {
                Direction dir = (Direction) rawDir;
                int nx = x + dir.getStepX();
                int ny = y + dir.getStepY();
                int nz = z + dir.getStepZ();
                if (!isWithinFloodBounds(origin, nx, ny, nz)) {
                    continue;
                }
                if (!this.visitFloodCell(level, nx, ny, nz, cursor, openAir, partialAir, queue)) {
                    return false;
                }
            }
            return true;
        }

        private static boolean isWithinFloodBounds(BlockPos origin, int nx, int ny, int nz) {
            return Math.abs(nx - origin.getX()) <= 48
                && Math.abs(nz - origin.getZ()) <= 48
                && Math.abs(ny - origin.getY()) <= 32;
        }

        private boolean visitFloodCell(
            ClientLevel level,
            int nx,
            int ny,
            int nz,
            MutableBlockPos cursor,
            LongOpenHashSet openAir,
            LongOpenHashSet partialAir,
            LongArrayFIFOQueue queue
        ) {
            long neighborPacked = BlockPos.asLong(nx, ny, nz);
            if (openAir.contains(neighborPacked) || partialAir.contains(neighborPacked)) {
                return true;
            }
            cursor.set(nx, ny, nz);
            if (!level.isLoaded(cursor)) {
                return false;
            }
            VoxelShape shape = level.getBlockState(cursor).getCollisionShape(level, cursor);
            if (shape.isEmpty()) {
                openAir.add(neighborPacked);
                if (openAir.size() > 150000) {
                    return false;
                }
                queue.enqueue(neighborPacked);
                return true;
            }
            if (isCenterPassable(shape)) {
                partialAir.add(neighborPacked);
            }
            return true;
        }

        private static boolean isCenterPassable(VoxelShape shape) {
            for (AABB box : shape.toAabbs()) {
                if (box.intersects(SunGeckoArenaMap.getREGION_BOUNDS())) {
                    return false;
                }
            }
            return true;
        }

        private Map buildFloorHeightMap(ClientLevel level, LongOpenHashSet openAir, List positions) {
            HashMap floorMap = new HashMap();
            for (Object item : positions) {
                BlockPos pos = (BlockPos) item;
                BlockPos below = pos.below();
                if (openAir.contains(below.asLong()) || !openAir.contains(pos.above().asLong())) {
                    continue;
                }
                VoxelShape belowShape = level.getBlockState(below).getCollisionShape(level, below);
                if (!belowShape.isEmpty()) {
                    floorMap.put(pos, (double) below.getY() + belowShape.max(Axis.Y));
                }
            }
            return floorMap;
        }

        private Map buildWallDirectionsMap(ClientLevel level, Set floorCells) {
            int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(floorCells, 10)), 16);
            LinkedHashMap rawWalls = new LinkedHashMap(capacity);
            for (Object item : floorCells) {
                BlockPos pos = (BlockPos) item;
                List collisionBoxes = collectTwoBlockCollisionBoxes(level, pos);
                Set blockedDirections = findIntersectingWallDirections(collisionBoxes);
                rawWalls.put(pos, blockedDirections);
            }
            LinkedHashMap nonEmptyWalls = new LinkedHashMap();
            for (Object rawEntry : rawWalls.entrySet()) {
                Entry entry = (Entry) rawEntry;
                Set dirs = (Set) entry.getValue();
                if (!dirs.isEmpty()) {
                    nonEmptyWalls.put(entry.getKey(), dirs);
                }
            }
            return nonEmptyWalls;
        }

        private static List collectTwoBlockCollisionBoxes(ClientLevel level, BlockPos pos) {
            Collection boxes = new ArrayList();
            CollectionsKt.addAll(boxes, level.getBlockState(pos).getCollisionShape(level, pos).toAabbs());
            BlockPos above = pos.above();
            CollectionsKt.addAll(boxes, level.getBlockState(above).getCollisionShape(level, above).toAabbs());
            return (List) boxes;
        }

        private static Set findIntersectingWallDirections(List collisionBoxes) {
            LinkedHashMap matched = new LinkedHashMap();
            for (Object rawEntry : SunGeckoArenaMap.getENTRIES_BY_KEY().entrySet()) {
                Entry entry = (Entry) rawEntry;
                AABB wallRegion = (AABB) entry.getValue();
                if (intersectsAny(collisionBoxes, wallRegion)) {
                    matched.put(entry.getKey(), wallRegion);
                }
            }
            return matched.keySet();
        }

        private static boolean intersectsAny(List boxes, AABB targetRegion) {
            for (Object item : boxes) {
                AABB box = (AABB) item;
                if (box.intersects(targetRegion)) {
                    return true;
                }
            }
            return false;
        }

        private boolean isEmptyCollision(ClientLevel level, BlockPos pos) {
            return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
        }

        public static final class DirectionEntriesCache {

            public static final EnumEntries ENUM_ENTRIES = EnumEntriesKt.enumEntries(Direction.values());
        }
    }
}
