package zip.nebula.client.feature.dungeonsolvers.puzzle.solver;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.dungeonsolvers.puzzle.DungeonPuzzleType;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowBallisticsSolver;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

public final class BlazeSolverSupport {
    private static final Regex MOB_NAMETAG_REGEX = new Regex("^\\[Lv\\d+].*\\bBlaze [\\d,]+/([\\d,]+)\u2764$");

    private static final List<Vec3> AIM_SAMPLE_OFFSETS = List.of(
        Vec3.ZERO,
        new Vec3(0.0, 0.25, 0.0),
        new Vec3(0.0, -0.25, 0.0),
        new Vec3(0.2, 0.0, 0.0),
        new Vec3(-0.2, 0.0, 0.0),
        new Vec3(0.0, 0.0, 0.2),
        new Vec3(0.0, 0.0, -0.2)
    );

    private static final List<BlockPos> HIGHER_BLAZE_SPOTS = List.of(
        new BlockPos(10, 94, 19),
        new BlockPos(22, 88, 17),
        new BlockPos(10, 112, 19),
        new BlockPos(20, 85, 11)
    );

    private static final List<BlockPos> LOWER_BLAZE_SPOTS = List.of(
        new BlockPos(21, 57, 18),
        new BlockPos(9, 45, 18),
        new BlockPos(12, 61, 21),
        new BlockPos(20, 21, 19),
        new BlockPos(13, 50, 8),
        new BlockPos(24, 48, 17)
    );

    private BlazeSolverSupport() {
    }

    public record ShootableBlaze(Blaze entity, ArmorStand stand, int maxHealth) {
        public Blaze getEntity() {
            return this.entity;
        }

        public ArmorStand getStand() {
            return this.stand;
        }

        public int getMaxHealth() {
            return this.maxHealth;
        }
    }

    public static List<BlockPos> getPlatformSpots(DungeonRoom room) {
        boolean isHigher = Objects.equals(room.getData().getName(), DungeonPuzzleType.HIGHER_BLAZE.getLabel());
        return isHigher ? HIGHER_BLAZE_SPOTS : LOWER_BLAZE_SPOTS;
    }

    public static boolean areRoomChunksLoaded(DungeonRoom room) {
        int minChunkX = (room.getGridX() - 15) >> 4;
        int maxChunkX = (room.getGridX() + 16) >> 4;
        int minChunkZ = (room.getGridZ() - 15) >> 4;
        int maxChunkZ = (room.getGridZ() + 16) >> 4;
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!DungeonRoomCatalog.INSTANCE.canHandleCount(cx << 4, cz << 4)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean isInsideRoomBounds(DungeonRoom room, Vec3 pos) {
        double minX = (double) room.getGridX() - 15.0;
        double maxX = (double) room.getGridX() + 17.0;
        if (pos.x < minX || pos.x > maxX) {
            return false;
        }
        double minZ = (double) room.getGridZ() - 15.0;
        double maxZ = (double) room.getGridZ() + 17.0;
        if (pos.z < minZ || pos.z > maxZ) {
            return false;
        }
        double minY = MinecraftAccessor.getLevel().getMinY();
        double maxY = (double) MinecraftAccessor.getLevel().getMaxY() + 1.0;
        return pos.y >= minY && pos.y <= maxY;
    }

    public static List<ShootableBlaze> scanRoomBlazes(DungeonRoom room) {
        AABB roomBox = new AABB(
            (double) room.getGridX() - 15.0,
            MinecraftAccessor.getLevel().getMinY(),
            (double) room.getGridZ() - 15.0,
            (double) room.getGridX() + 17.0,
            (double) MinecraftAccessor.getLevel().getMaxY() + 1.0,
            (double) room.getGridZ() + 17.0
        );
        Sequence<?> entities = MobHeadTextureUtil.resolveSequenceForBounds(roomBox);
        Map<Integer, ShootableBlaze> uniqueByEntityId = new LinkedHashMap<>();
        for (Object entityObj : SequencesKt.toList(entities)) {
            if (!(entityObj instanceof ArmorStand stand) || !isRoomArmorStand(room, stand)) {
                continue;
            }
            ShootableBlaze parsed = resolveBlazeFromNametag(stand);
            if (parsed != null) {
                uniqueByEntityId.putIfAbsent(parsed.getEntity().getId(), parsed);
            }
        }
        List<ShootableBlaze> blazes = new ArrayList<>(uniqueByEntityId.values());
        boolean isLowerFirst = Objects.equals(room.getData().getName(), DungeonPuzzleType.LOWER_BLAZE.getLabel());
        Comparator<ShootableBlaze> healthComparator = isLowerFirst
            ? Comparator.comparingInt(ShootableBlaze::getMaxHealth).reversed()
            : Comparator.comparingInt(ShootableBlaze::getMaxHealth);
        blazes.sort(healthComparator.thenComparingInt(b -> b.getEntity().getId()));
        return blazes;
    }

    private static boolean isRoomArmorStand(DungeonRoom room, ArmorStand stand) {
        return stand.isAlive()
            && !stand.isRemoved()
            && DungeonRoomCatalog.INSTANCE.resolveEntry(stand.blockPosition()) == room;
    }

    private static ShootableBlaze resolveBlazeFromNametag(ArmorStand stand) {
        Component customName = stand.getCustomName();
        if (customName == null) {
            return null;
        }
        String stripped = NebulaRuntime.parseTextSecondary(customName.getString());
        if (stripped == null) {
            return null;
        }
        MatchResult match = MOB_NAMETAG_REGEX.matchEntire(stripped);
        if (match == null) {
            return null;
        }
        Integer maxHealth = StringsKt.toIntOrNull(match.getGroupValues().get(1).replace(",", ""));
        if (maxHealth == null || maxHealth <= 0) {
            return null;
        }
        Blaze closestBlaze = findClosestAliveBlazeBelow(stand);
        if (closestBlaze == null) {
            return null;
        }
        return new ShootableBlaze(closestBlaze, stand, maxHealth);
    }

    private static Blaze findClosestAliveBlazeBelow(ArmorStand stand) {
        AABB searchBounds = stand.getBoundingBox().expandTowards(0.0, -2.0, 0.0);
        Blaze best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (Object obj : SequencesKt.toList(MobHeadTextureUtil.resolveSequenceForBounds(searchBounds))) {
            if (!(obj instanceof Blaze blaze) || !blaze.isAlive() || blaze.isRemoved()) {
                continue;
            }
            double distSq = blaze.distanceToSqr(stand.position());
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = blaze;
            }
        }
        return best;
    }

    public static boolean hasDuplicateMaxHealth(List<ShootableBlaze> blazes) {
        for (Pair<ShootableBlaze, ShootableBlaze> pair : CollectionsKt.zipWithNext(blazes)) {
            if (pair.component1().getMaxHealth() == pair.component2().getMaxHealth()) {
                return true;
            }
        }
        return false;
    }

    public static ShortbowBallisticsSolver.BallisticsQuery buildBallisticsQuery(
        DungeonRoom room,
        ShootableBlaze target,
        List<ShootableBlaze> allBlazes
    ) {
        int targetIndex = -1;
        List<AABB> allBoxes = new ArrayList<>(allBlazes.size());
        for (int i = 0; i < allBlazes.size(); i++) {
            ShootableBlaze item = allBlazes.get(i);
            if (item.getEntity() == target.getEntity()) {
                targetIndex = i;
            }
            allBoxes.add(item.getEntity().getBoundingBox());
        }
        List<AABB> otherBoxes = new ArrayList<>(Math.max(0, allBoxes.size() - 1));
        for (int i = 0; i < allBoxes.size(); i++) {
            if (i != targetIndex) {
                otherBoxes.add(allBoxes.get(i));
            }
        }
        int expectedIdx = targetIndex;
        Function1 inRoomBounds = vec -> isInsideRoomBounds(room, (Vec3) vec);
        Function1 isExpectedHit = hit -> ((BowTrajectorySolver.MultiTargetHit) hit).getTargetIndex() == expectedIdx;
        Function1 isAnyEntityHit = hit -> ((BowTrajectorySolver.MultiTargetHit) hit).getTargetIndex() >= 0;
        return new ShortbowBallisticsSolver.BallisticsQuery(allBoxes, inRoomBounds, isExpectedHit, isAnyEntityHit, otherBoxes);
    }

    public static Rotation resolveAimRotation(
        DungeonRoom room,
        Vec3 eyePos,
        ShootableBlaze target,
        List<ShootableBlaze> allBlazes,
        BowStats bowStats
    ) {
        AABB box = target.getEntity().getBoundingBox();
        List<Vec3> candidatePoints = new ArrayList<>(AIM_SAMPLE_OFFSETS.size());
        for (Vec3 offset : AIM_SAMPLE_OFFSETS) {
            candidatePoints.add(box.getCenter().add(
                offset.x * box.getXsize(),
                offset.y * box.getYsize(),
                offset.z * box.getZsize()
            ));
        }
        return ShortbowBallisticsSolver.INSTANCE.resolveRotation(
            eyePos, candidatePoints, bowStats, buildBallisticsQuery(room, target, allBlazes)
        );
    }

    public static List<BlockPos> bfsBestSpotPath(
        BlockPos startSpot,
        Function<BlockPos, List<BlockPos>> neighborProvider,
        ToIntFunction<BlockPos> spotScorer
    ) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Map<BlockPos, BlockPos> parentMap = new HashMap<>();
        queue.addLast(startSpot);
        parentMap.put(startSpot, startSpot);

        BlockPos bestSpot = null;
        int bestScore = 0;
        while (!queue.isEmpty()) {
            BlockPos current = queue.removeFirst();
            int score = spotScorer.applyAsInt(current);
            if (score > bestScore) {
                bestSpot = current;
                bestScore = score;
            }
            for (BlockPos neighbor : neighborProvider.apply(current)) {
                if (!parentMap.containsKey(neighbor)) {
                    parentMap.put(neighbor, current);
                    queue.addLast(neighbor);
                }
            }
        }
        if (bestSpot == null) {
            return null;
        }
        ArrayDeque<BlockPos> path = new ArrayDeque<>();
        for (BlockPos cursor = bestSpot; !Objects.equals(cursor, startSpot); cursor = parentMap.get(cursor)) {
            path.addFirst(cursor);
        }
        return new ArrayList<>(path);
    }
}
