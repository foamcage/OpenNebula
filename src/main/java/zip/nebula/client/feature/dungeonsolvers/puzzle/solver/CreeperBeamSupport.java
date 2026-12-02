package zip.nebula.client.feature.dungeonsolvers.puzzle.solver;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.io.TextStreamsKt;
import kotlin.text.Charsets;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.json.Json;
import net.minecraft.core.BlockPos;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;

public final class CreeperBeamSupport {
    private static final List<Color> BEAM_COLORS = List.of(
        new Color(255, 170, 0),
        new Color(85, 255, 85),
        new Color(255, 85, 255),
        new Color(0, 170, 170),
        new Color(255, 255, 85),
        new Color(170, 0, 0),
        Color.WHITE,
        new Color(170, 0, 170)
    );

    public static final List<Vec3> AIM_SAMPLE_OFFSETS = List.of(
        Vec3.ZERO,
        new Vec3(0.25, 0.0, 0.0),
        new Vec3(-0.25, 0.0, 0.0),
        new Vec3(0.0, 0.25, 0.0),
        new Vec3(0.0, -0.25, 0.0),
        new Vec3(0.0, 0.0, 0.25),
        new Vec3(0.0, 0.0, -0.25)
    );

    public static final List<BlockPos> PLATFORM_LOCAL_SPOTS = buildPlatformSpots();

    private CreeperBeamSupport() {
    }

    public record BeamPair(BlockPos first, BlockPos second, Color color) {
        public BlockPos getFirst() {
            return this.first;
        }

        public BlockPos getSecond() {
            return this.second;
        }

        public Color getColor() {
            return this.color;
        }

        public BeamPair toWorld(RoomTransform transform) {
            return new BeamPair(
                transform.localToWorldPos(this.first),
                transform.localToWorldPos(this.second),
                this.color
            );
        }

        public boolean containsEndpoint(Object pos) {
            return Objects.equals(pos, this.first) || Objects.equals(pos, this.second);
        }

        public BlockPos otherEndpoint(BlockPos pos) {
            return Objects.equals(pos, this.first) ? this.second : this.first;
        }
    }

    private static List<BlockPos> buildPlatformSpots() {
        List<BlockPos> spots = new ArrayList<>(8);
        for (int x = 14; x <= 16; x++) {
            for (int z = 14; z <= 16; z++) {
                if (x != 15 || z != 15) {
                    spots.add(new BlockPos(x, 74, z));
                }
            }
        }
        return List.copyOf(spots);
    }

    public static List<BeamPair> loadBeamSolutions() {
        try {
            Resource resource = MinecraftAccessor.getInstance()
                .getResourceManager()
                .getResource(NebulaRuntime.resolveNebula("dungeons/creeper-beams-solutions.json"))
                .get();
            List<?> rawList = decodeSolutionsJson(resource);
            List<BeamPair> pairs = new ArrayList<>(rawList.size());
            for (int i = 0; i < rawList.size(); i++) {
                List<?> coords = (List<?>) rawList.get(i);
                if (coords.size() != 6) {
                    throw new IllegalArgumentException("A beam pair must contain two block positions");
                }
                BlockPos first = new BlockPos(
                    ((Number) coords.get(0)).intValue(),
                    ((Number) coords.get(1)).intValue(),
                    ((Number) coords.get(2)).intValue()
                );
                BlockPos second = new BlockPos(
                    ((Number) coords.get(3)).intValue(),
                    ((Number) coords.get(4)).intValue(),
                    ((Number) coords.get(5)).intValue()
                );
                pairs.add(new BeamPair(first, second, BEAM_COLORS.get(i % BEAM_COLORS.size())));
            }
            return pairs;
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().error("Error loading Creeper Beam solutions.", ex);
            return CollectionsKt.emptyList();
        }
    }

    private static List<?> decodeSolutionsJson(Resource resource) throws Exception {
        try (InputStream stream = resource.open();
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream, Charsets.UTF_8), 8192)) {
            Json json = NebulaRuntime.getJSON();
            String text = TextStreamsKt.readText(reader);
            json.getSerializersModule();
            return (List<?>) json.decodeFromString(
                new ArrayListSerializer<>(new ArrayListSerializer<>(IntSerializer.INSTANCE)),
                text
            );
        }
    }

    public static boolean areRoomChunksLoaded(DungeonRoom room) {
        int minChunkX = (room.getGridX() - 15) >> 4;
        int maxChunkX = (room.getGridX() + 15) >> 4;
        int minChunkZ = (room.getGridZ() - 15) >> 4;
        int maxChunkZ = (room.getGridZ() + 15) >> 4;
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

    public static List<BeamPair> filterActiveBeamPairs(List<BeamPair> worldPairs) {
        List<BeamPair> active = new ArrayList<>();
        for (BeamPair pair : worldPairs) {
            Block blockA = WorldUtils.getLoadedBlockState(pair.getFirst()).getBlock();
            Block blockB = WorldUtils.getLoadedBlockState(pair.getSecond()).getBlock();
            if (isBeamTargetBlock(blockA)
                && isBeamTargetBlock(blockB)
                && (Objects.equals(blockA, Blocks.SEA_LANTERN) || Objects.equals(blockB, Blocks.SEA_LANTERN))) {
                active.add(pair);
            }
        }
        return active;
    }

    private static boolean isBeamTargetBlock(Block block) {
        return Objects.equals(block, Blocks.PRISMARINE) || Objects.equals(block, Blocks.SEA_LANTERN);
    }

    public static Set<BlockPos> collectRemainingSeaLanterns(List<BeamPair> activePairs) {
        Set<BlockPos> lanterns = new LinkedHashSet<>();
        for (BeamPair pair : activePairs) {
            if (Objects.equals(WorldUtils.getLoadedBlockState(pair.getFirst()).getBlock(), Blocks.SEA_LANTERN)) {
                lanterns.add(pair.getFirst());
            }
            if (Objects.equals(WorldUtils.getLoadedBlockState(pair.getSecond()).getBlock(), Blocks.SEA_LANTERN)) {
                lanterns.add(pair.getSecond());
            }
        }
        return lanterns;
    }
}
